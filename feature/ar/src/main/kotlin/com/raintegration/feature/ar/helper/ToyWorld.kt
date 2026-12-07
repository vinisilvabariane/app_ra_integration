package com.raintegration.feature.ar.helper

import com.raintegration.feature.ar.model.ToyBody
import com.raintegration.feature.ar.model.ToyHit
import com.raintegration.feature.ar.model.ToyImpact
import com.raintegration.feature.ar.policy.ToyPhysicsPolicy
import com.raintegration.feature.ar.state.ToyShape
import com.bulletphysics.collision.broadphase.DbvtBroadphase
import com.bulletphysics.collision.dispatch.CollisionDispatcher
import com.bulletphysics.collision.dispatch.CollisionFlags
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
import kotlin.math.hypot
import kotlin.math.sqrt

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
    private val walls = ArrayList<RigidBody>()
    private val pusherBodies = arrayOfNulls<RigidBody>(ToyPhysicsPolicy.MAX_PUSHERS)
    private val pusherActive = BooleanArray(ToyPhysicsPolicy.MAX_PUSHERS)
    private val pusherNow = FloatArray(ToyPhysicsPolicy.MAX_PUSHERS * 3)
    private val pusherGoal = FloatArray(ToyPhysicsPolicy.MAX_PUSHERS * 3)
    private val scaling = Vector3f()
    private var halfWidth = Float.MAX_VALUE
    private var pending = 0f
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

    fun setWalls(halfWidthMeters: Float) {
        if (halfWidthMeters <= 0f || halfWidthMeters == halfWidth) return
        halfWidth = halfWidthMeters
        walls.forEach(world::removeRigidBody)
        walls.clear()
        walls.add(addPlane(Vector3f(1f, 0f, 0f), -halfWidthMeters * SCALE))
        walls.add(addPlane(Vector3f(-1f, 0f, 0f), -halfWidthMeters * SCALE))
        rigidBodies.values.forEach { it.activate() }
    }

    fun setPushers(values: FloatArray) {
        for (index in 0 until ToyPhysicsPolicy.MAX_PUSHERS) {
            val at = index * 3
            val radius = if (at + 2 < values.size) values[at + 2] else 0f
            if (radius <= 0f) {
                if (pusherActive[index]) {
                    pusherActive[index] = false
                    pusherBodies[index]?.let(world::removeRigidBody)
                }
                continue
            }
            pusherGoal[at] = values[at]
            pusherGoal[at + 1] = values[at + 1]
            pusherGoal[at + 2] = radius
            val jump = hypot(pusherGoal[at] - pusherNow[at], pusherGoal[at + 1] - pusherNow[at + 1])
            if (!pusherActive[index] || jump > ToyPhysicsPolicy.PUSHER_JUMP_METERS) placePusher(index)
        }
    }

    fun step(seconds: Float, nowMs: Long): List<ToyImpact> {
        pending += seconds
        val planned = (pending / ToyPhysicsPolicy.FIXED_STEP_SECONDS + STEP_ROUNDING).toInt().coerceAtMost(ToyPhysicsPolicy.MAX_SUBSTEPS)
        pending = (pending - planned * ToyPhysicsPolicy.FIXED_STEP_SECONDS).coerceIn(0f, ToyPhysicsPolicy.FIXED_STEP_SECONDS)
        val found = ArrayList<ToyImpact>()
        for (done in 0 until planned) {
            pullGrabbed()
            movePushers(planned - done)
            world.stepSimulation(ToyPhysicsPolicy.FIXED_STEP_SECONDS, 0)
            flatten()
            found.addAll(impacts(nowMs))
        }
        rigidBodies.forEach { (id, body) -> toys[id]?.let { sync(it, body) } }
        return found
    }

    fun strays(): List<Int> = toys.values
        .filter {
            abs(it.x) > halfWidth + ToyPhysicsPolicy.STRAY_MARGIN_METERS ||
                it.y < -ToyPhysicsPolicy.STRAY_MARGIN_METERS ||
                it.y > ToyPhysicsPolicy.STRAY_HEIGHT_METERS
        }
        .map { it.id }

    fun pickAt(x: Float, y: Float, skipId: Int? = null): ToyHit? =
        pick(floatArrayOf(x, y, PICK_DEPTH_METERS, 0f, 0f, -1f), skipId)

    fun nearest(x: Float, y: Float, reachMeters: Float): ToyBody? = toys.values
        .map { it to hypot(it.x - x, it.y - y) - ToyPhysicsPolicy.halfHeight(it.shape, it.scale) }
        .filter { it.second <= reachMeters }
        .minByOrNull { it.second }
        ?.first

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

    fun carryTo(x: Float, y: Float) {
        grabTarget.set(x * SCALE, y * SCALE, 0f)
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
        val spin = Matrix3f().apply { rotZ(radians) }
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
        linear.scale(ToyPhysicsPolicy.GRAB_GAIN)
        clamp(linear, ToyPhysicsPolicy.GRAB_MAX_SPEED * SCALE)
        body.setLinearVelocity(linear)
        body.getAngularVelocity(angular)
        angular.scale(GRAB_SPIN_DAMPING)
        body.setAngularVelocity(angular)
        body.activate()
    }

    private fun addPlane(normal: Vector3f, constant: Float): RigidBody {
        val origin = Transform().apply { setIdentity() }
        val body = RigidBody(RigidBodyConstructionInfo(0f, DefaultMotionState(origin), StaticPlaneShape(normal, constant), Vector3f()))
        body.friction = WALL_FRICTION
        body.restitution = FLOOR_RESTITUTION
        world.addRigidBody(body)
        return body
    }

    private fun placePusher(index: Int) {
        val at = index * 3
        pusherNow[at] = pusherGoal[at]
        pusherNow[at + 1] = pusherGoal[at + 1]
        pusherNow[at + 2] = pusherGoal[at + 2]
        val body = pusherBodies[index] ?: createPusher().also { pusherBodies[index] = it }
        if (pusherActive[index]) world.removeRigidBody(body)
        transform.setIdentity()
        transform.origin.set(pusherNow[at] * SCALE, pusherNow[at + 1] * SCALE, 0f)
        body.setWorldTransform(transform)
        body.setInterpolationWorldTransform(transform)
        (body.motionState as DefaultMotionState).graphicsWorldTrans.set(transform)
        linear.set(0f, 0f, 0f)
        body.setLinearVelocity(linear)
        body.setInterpolationLinearVelocity(linear)
        resizePusher(body, pusherNow[at + 2])
        world.addRigidBody(body)
        pusherActive[index] = true
    }

    private fun createPusher(): RigidBody {
        val start = Transform().apply { setIdentity() }
        val body = RigidBody(RigidBodyConstructionInfo(0f, DefaultMotionState(start), SphereShape(1f), Vector3f()))
        body.collisionFlags = body.collisionFlags or CollisionFlags.KINEMATIC_OBJECT
        body.activationState = CollisionObject.DISABLE_DEACTIVATION
        body.friction = PUSHER_FRICTION
        body.restitution = PUSHER_RESTITUTION
        body.userPointer = PUSHER_TAG
        return body
    }

    private fun resizePusher(body: RigidBody, radiusMeters: Float) {
        val radius = radiusMeters * SCALE
        scaling.set(radius, radius, radius)
        body.collisionShape.setLocalScaling(scaling)
    }

    private fun movePushers(stepsLeft: Int) {
        val reach = ToyPhysicsPolicy.PUSHER_MAX_SPEED * ToyPhysicsPolicy.FIXED_STEP_SECONDS
        for (index in 0 until ToyPhysicsPolicy.MAX_PUSHERS) {
            if (!pusherActive[index]) continue
            val body = pusherBodies[index] ?: continue
            val at = index * 3
            var dx = (pusherGoal[at] - pusherNow[at]) / stepsLeft
            var dy = (pusherGoal[at + 1] - pusherNow[at + 1]) / stepsLeft
            val length = sqrt(dx * dx + dy * dy)
            if (length > reach) {
                dx *= reach / length
                dy *= reach / length
            }
            pusherNow[at] += dx
            pusherNow[at + 1] += dy
            if (abs(pusherGoal[at + 2] - pusherNow[at + 2]) > pusherNow[at + 2] * PUSHER_RESIZE_STEP) {
                pusherNow[at + 2] = pusherGoal[at + 2]
                resizePusher(body, pusherNow[at + 2])
            }
            (body.motionState as DefaultMotionState).graphicsWorldTrans.origin.set(pusherNow[at] * SCALE, pusherNow[at + 1] * SCALE, 0f)
        }
    }

    private fun flatten() {
        rigidBodies.values.forEach { body ->
            body.getCenterOfMassTransform(transform)
            if (transform.origin.z != 0f) {
                transform.origin.z = 0f
                body.setCenterOfMassTransform(transform)
            }
            body.getLinearVelocity(linear)
            if (linear.z != 0f) {
                linear.z = 0f
                body.setLinearVelocity(linear)
            }
        }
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
        const val WALL_FRICTION = 0.4f
        const val PUSHER_FRICTION = 0.9f
        const val PUSHER_RESTITUTION = 0.15f
        const val PUSHER_RESIZE_STEP = 0.08f
        const val PUSHER_TAG = "pusher"
        const val PICK_DEPTH_METERS = 2f
        const val STEP_ROUNDING = 0.001f
    }
}
