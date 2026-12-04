package com.raintegration.feature.ar.helper

import com.raintegration.feature.ar.model.ToyBody
import com.raintegration.feature.ar.model.ToyHit
import com.raintegration.feature.ar.model.ToyImpact
import com.raintegration.feature.ar.policy.ToyPhysicsPolicy
import com.raintegration.feature.ar.state.ToyShape
import com.bulletphysics.collision.broadphase.DbvtBroadphase
import com.bulletphysics.collision.dispatch.CollisionDispatcher
import com.bulletphysics.collision.dispatch.CollisionObject
import com.bulletphysics.collision.dispatch.CollisionWorld
import com.bulletphysics.collision.dispatch.DefaultCollisionConfiguration
import com.bulletphysics.collision.shapes.BoxShape
import com.bulletphysics.collision.shapes.CollisionShape
import com.bulletphysics.collision.shapes.ConeShape
import com.bulletphysics.collision.shapes.CylinderShape
import com.bulletphysics.collision.shapes.SphereShape
import com.bulletphysics.collision.shapes.StaticPlaneShape
import com.bulletphysics.dynamics.DiscreteDynamicsWorld
import com.bulletphysics.dynamics.RigidBody
import com.bulletphysics.dynamics.RigidBodyConstructionInfo
import com.bulletphysics.dynamics.constraintsolver.SequentialImpulseConstraintSolver
import com.bulletphysics.linearmath.DefaultMotionState
import com.bulletphysics.linearmath.Transform
import javax.vecmath.Matrix3f
import javax.vecmath.Quat4f
import javax.vecmath.Vector3f
import kotlin.math.abs

internal class ToyWorld {
    private val configuration = DefaultCollisionConfiguration()
    private val dispatcher = CollisionDispatcher(configuration)
    private val world = DiscreteDynamicsWorld(dispatcher, DbvtBroadphase(), SequentialImpulseConstraintSolver(), configuration)
    private val rigidBodies = LinkedHashMap<Int, RigidBody>()
    private val toys = LinkedHashMap<Int, ToyBody>()
    private val lastImpactMs = HashMap<Int, Long>()
    private val transform = Transform()
    private val rotation = Quat4f()
    private val linear = Vector3f()
    private val angular = Vector3f()
    private val grabTarget = Vector3f()
    private var grabbedId: Int? = null
    private var nextId = 1

    val bodies: Collection<ToyBody> get() = toys.values

    val size: Int get() = toys.size

    init {
        world.setGravity(Vector3f(0f, -ToyPhysicsPolicy.GRAVITY * SCALE, 0f))
        val origin = Transform().apply { setIdentity() }
        val floorShape = StaticPlaneShape(Vector3f(0f, 1f, 0f), 0f)
        val floor = RigidBody(RigidBodyConstructionInfo(0f, DefaultMotionState(origin), floorShape, Vector3f()))
        floor.friction = FLOOR_FRICTION
        floor.restitution = FLOOR_RESTITUTION
        world.addRigidBody(floor)
    }

    fun toy(id: Int): ToyBody? = toys[id]

    fun add(
        shape: ToyShape,
        tint: Int,
        scale: Float,
        position: FloatArray,
        velocity: FloatArray = floatArrayOf(0f, 0f, 0f),
        nowMs: Long = 0L,
    ): ToyBody {
        val toy = ToyBody(nextId++, shape, tint, scale, nowMs)
        toy.x = position[0]
        toy.y = position[1]
        toy.z = position[2]
        toys[toy.id] = toy
        val start = Vector3f(velocity[0] * SCALE, velocity[1] * SCALE, velocity[2] * SCALE)
        rigidBodies[toy.id] = createRigidBody(toy, Quat4f(0f, 0f, 0f, 1f), start, Vector3f())
        return toy
    }

    fun remove(id: Int) {
        rigidBodies.remove(id)?.let(world::removeRigidBody)
        toys.remove(id)
        lastImpactMs.remove(id)
        if (grabbedId == id) grabbedId = null
    }

    fun clear() {
        toys.keys.toList().forEach(::remove)
    }

    fun step(seconds: Float, nowMs: Long): List<ToyImpact> {
        pullGrabbed()
        world.stepSimulation(seconds, ToyPhysicsPolicy.MAX_SUBSTEPS, ToyPhysicsPolicy.FIXED_STEP_SECONDS)
        rigidBodies.forEach { (id, body) -> toys[id]?.let { sync(it, body) } }
        return impacts(nowMs)
    }

    fun strays(): List<Int> = toys.values
        .filter { abs(it.x) > ToyPhysicsPolicy.ARENA_RADIUS_METERS || abs(it.z) > ToyPhysicsPolicy.ARENA_RADIUS_METERS || it.y < STRAY_DEPTH }
        .map { it.id }

    fun pick(ray: FloatArray, skipId: Int? = null): ToyHit? {
        val range = ToyPhysicsPolicy.PICK_RANGE_METERS
        val from = Vector3f(ray[0] * SCALE, ray[1] * SCALE, ray[2] * SCALE)
        val to = Vector3f((ray[0] + ray[3] * range) * SCALE, (ray[1] + ray[4] * range) * SCALE, (ray[2] + ray[5] * range) * SCALE)
        val skipped = skipId?.let { rigidBodies[it] }
        val callback = object : CollisionWorld.ClosestRayResultCallback(from, to) {
            override fun addSingleResult(rayResult: CollisionWorld.LocalRayResult, normalInWorldSpace: Boolean): Float {
                val hit = rayResult.collisionObject
                if (hit === skipped || hit.userPointer !is Int) return closestHitFraction
                return super.addSingleResult(rayResult, normalInWorldSpace)
            }
        }
        world.rayTest(from, to, callback)
        if (!callback.hasHit()) return null
        val id = callback.collisionObject.userPointer as? Int ?: return null
        val point = callback.hitPointWorld
        return ToyHit(id, point.x / SCALE, point.y / SCALE, point.z / SCALE)
    }

    fun grab(id: Int) {
        val body = rigidBodies[id] ?: return
        val toy = toys[id] ?: return
        grabbedId = id
        grabTarget.set(toy.x * SCALE, toy.y * SCALE, toy.z * SCALE)
        body.activationState = CollisionObject.DISABLE_DEACTIVATION
    }

    fun carryTo(target: FloatArray) {
        grabTarget.set(target[0] * SCALE, target[1] * SCALE, target[2] * SCALE)
    }

    fun release() {
        val body = grabbedId?.let { rigidBodies[it] }
        grabbedId = null
        body ?: return
        body.forceActivationState(CollisionObject.ACTIVE_TAG)
        body.getLinearVelocity(linear)
        clamp(linear, ToyPhysicsPolicy.RELEASE_MAX_SPEED * SCALE)
        body.setLinearVelocity(linear)
        body.activate()
    }

    fun rescale(id: Int, scale: Float) {
        val toy = toys[id] ?: return
        val old = rigidBodies[id] ?: return
        old.getCenterOfMassTransform(transform)
        transform.getRotation(rotation)
        old.getLinearVelocity(linear)
        old.getAngularVelocity(angular)
        val lift = ToyPhysicsPolicy.halfHeight(toy.shape, scale) - ToyPhysicsPolicy.halfHeight(toy.shape, toy.scale)
        world.removeRigidBody(old)
        toy.scale = scale
        toy.y += lift.coerceAtLeast(0f)
        val body = createRigidBody(toy, Quat4f(rotation), Vector3f(linear), Vector3f(angular))
        rigidBodies[id] = body
        if (grabbedId == id) body.activationState = CollisionObject.DISABLE_DEACTIVATION
    }

    fun turn(id: Int, radians: Float) {
        val body = rigidBodies[id] ?: return
        body.getCenterOfMassTransform(transform)
        val spin = Matrix3f().apply { rotY(radians) }
        spin.mul(transform.basis)
        transform.basis.set(spin)
        body.setCenterOfMassTransform(transform)
        body.motionState.setWorldTransform(transform)
        body.activate()
    }

    private fun createRigidBody(toy: ToyBody, orientation: Quat4f, linearVelocity: Vector3f, angularVelocity: Vector3f): RigidBody {
        val shape = collisionShape(toy.shape, toy.scale)
        val mass = ToyPhysicsPolicy.mass(toy.shape, toy.scale)
        val inertia = Vector3f()
        shape.calculateLocalInertia(mass, inertia)
        val start = Transform().apply {
            setIdentity()
            origin.set(toy.x * SCALE, toy.y * SCALE, toy.z * SCALE)
            setRotation(orientation)
        }
        val body = RigidBody(RigidBodyConstructionInfo(mass, DefaultMotionState(start), shape, inertia))
        body.friction = TOY_FRICTION
        body.restitution = ToyPhysicsPolicy.restitution(toy.shape)
        body.setDamping(LINEAR_DAMPING, ANGULAR_DAMPING)
        body.userPointer = toy.id
        body.setLinearVelocity(linearVelocity)
        body.setAngularVelocity(angularVelocity)
        world.addRigidBody(body)
        return body
    }

    private fun collisionShape(shape: ToyShape, scale: Float): CollisionShape {
        val unit = scale * SCALE
        return when (shape) {
            ToyShape.CUBE -> (ToyPhysicsPolicy.CUBE_HALF * unit).let { BoxShape(Vector3f(it, it, it)) }
            ToyShape.BALL -> SphereShape(ToyPhysicsPolicy.BALL_RADIUS * unit)
            ToyShape.CYLINDER -> CylinderShape(
                Vector3f(
                    ToyPhysicsPolicy.CYLINDER_RADIUS * unit,
                    ToyPhysicsPolicy.CYLINDER_HALF_HEIGHT * unit,
                    ToyPhysicsPolicy.CYLINDER_RADIUS * unit,
                ),
            )
            ToyShape.CONE -> ConeShape(ToyPhysicsPolicy.CONE_RADIUS * unit, ToyPhysicsPolicy.CONE_HEIGHT * unit)
        }
    }

    private fun pullGrabbed() {
        val body = grabbedId?.let { rigidBodies[it] } ?: return
        body.getCenterOfMassTransform(transform)
        linear.sub(grabTarget, transform.origin)
        val sideways = ToyPhysicsPolicy.carrySidewaysFactor(linear.y / SCALE)
        linear.x *= sideways
        linear.z *= sideways
        linear.scale(ToyPhysicsPolicy.GRAB_GAIN)
        clamp(linear, ToyPhysicsPolicy.GRAB_MAX_SPEED * SCALE)
        body.setLinearVelocity(linear)
        body.getAngularVelocity(angular)
        angular.scale(GRAB_SPIN_DAMPING)
        body.setAngularVelocity(angular)
        body.activate()
    }

    private fun sync(toy: ToyBody, body: RigidBody) {
        body.getCenterOfMassTransform(transform)
        transform.getRotation(rotation)
        toy.x = transform.origin.x / SCALE
        toy.y = transform.origin.y / SCALE
        toy.z = transform.origin.z / SCALE
        toy.qx = rotation.x
        toy.qy = rotation.y
        toy.qz = rotation.z
        toy.qw = rotation.w
    }

    private fun impacts(nowMs: Long): List<ToyImpact> {
        val found = ArrayList<ToyImpact>()
        for (index in 0 until dispatcher.numManifolds) {
            val manifold = dispatcher.getManifoldByIndexInternal(index)
            var impulse = 0f
            for (contact in 0 until manifold.numContacts) {
                impulse = maxOf(impulse, manifold.getContactPoint(contact).appliedImpulse)
            }
            if (impulse <= 0f) continue
            val first = (manifold.body0 as? CollisionObject)?.userPointer as? Int
            val second = (manifold.body1 as? CollisionObject)?.userPointer as? Int
            val lighter = listOfNotNull(first, second).maxByOrNull { rigidBodies[it]?.invMass ?: 0f } ?: continue
            val speed = impulse * (rigidBodies[lighter]?.invMass ?: 0f) / SCALE
            if (speed < ToyPhysicsPolicy.MIN_IMPACT_SPEED) continue
            val last = lastImpactMs[lighter]
            if (last != null && nowMs - last < ToyPhysicsPolicy.IMPACT_COOLDOWN_MS) continue
            lastImpactMs[lighter] = nowMs
            listOfNotNull(first, second).forEach { id ->
                toys[id]?.let {
                    it.impactAtMs = nowMs
                    it.impactSpeed = speed
                }
            }
            found.add(ToyImpact(lighter, listOfNotNull(first, second).firstOrNull { it != lighter } ?: FLOOR_ID, speed))
        }
        return found
    }

    private fun clamp(vector: Vector3f, max: Float) {
        val length = vector.length()
        if (length > max) vector.scale(max / length)
    }

    private companion object {
        const val SCALE = ToyPhysicsPolicy.WORLD_SCALE
        const val FLOOR_ID = 0
        const val FLOOR_FRICTION = 0.9f
        const val FLOOR_RESTITUTION = 0.45f
        const val TOY_FRICTION = 0.75f
        const val LINEAR_DAMPING = 0.05f
        const val ANGULAR_DAMPING = 0.35f
        const val GRAB_SPIN_DAMPING = 0.85f
        const val STRAY_DEPTH = -1f
    }
}
