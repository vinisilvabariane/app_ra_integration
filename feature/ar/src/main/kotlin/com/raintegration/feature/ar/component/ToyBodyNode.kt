package com.raintegration.feature.ar.component

import com.raintegration.feature.ar.model.ToyBody
import com.raintegration.feature.ar.policy.ToyJuicePolicy
import com.raintegration.feature.ar.policy.ToyPhysicsPolicy
import com.raintegration.feature.ar.state.ToyShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import com.google.android.filament.MaterialInstance
import io.github.sceneview.SceneScope
import io.github.sceneview.math.Position
import io.github.sceneview.math.Scale
import io.github.sceneview.math.Size
import io.github.sceneview.node.Node

@Composable
internal fun SceneScope.ToyBodyNode(toy: ToyBody, material: MaterialInstance, nodes: MutableMap<Int, Node>) {
    val start = Position(toy.x, toy.y, toy.z)
    val hidden = Scale(ToyJuicePolicy.POP_START, ToyJuicePolicy.POP_START, ToyJuicePolicy.POP_START)
    val register: Node.() -> Unit = { nodes[toy.id] = this }
    when (toy.shape) {
        ToyShape.CUBE -> {
            val side = ToyPhysicsPolicy.CUBE_HALF * 2f
            CubeNode(size = Size(side, side, side), materialInstance = material, position = start, scale = hidden, apply = register)
        }
        ToyShape.BALL -> SphereNode(
            radius = ToyPhysicsPolicy.BALL_RADIUS,
            materialInstance = material,
            position = start,
            scale = hidden,
            apply = register,
        )
        ToyShape.CYLINDER -> CylinderNode(
            radius = ToyPhysicsPolicy.CYLINDER_RADIUS,
            height = ToyPhysicsPolicy.CYLINDER_HALF_HEIGHT * 2f,
            materialInstance = material,
            position = start,
            scale = hidden,
            apply = register,
        )
        ToyShape.CONE -> ConeNode(
            radius = ToyPhysicsPolicy.CONE_RADIUS,
            height = ToyPhysicsPolicy.CONE_HEIGHT,
            materialInstance = material,
            position = start,
            scale = hidden,
            apply = register,
        )
    }
    DisposableEffect(toy.id) {
        onDispose { nodes.remove(toy.id) }
    }
}
