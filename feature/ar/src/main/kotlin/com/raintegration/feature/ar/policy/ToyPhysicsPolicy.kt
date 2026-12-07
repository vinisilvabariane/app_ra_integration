package com.raintegration.feature.ar.policy

import com.raintegration.feature.ar.state.ToyShape

internal object ToyPhysicsPolicy {
    const val WORLD_SCALE = 10f
    const val GRAVITY = 9.8f
    const val FIXED_STEP_SECONDS = 1f / 120f
    const val MAX_SUBSTEPS = 8
    const val MAX_FRAME_SECONDS = 0.05f
    const val MAX_BODIES = 16
    const val MIN_SCALE = 0.5f
    const val MAX_SCALE = 2f
    const val GRAB_GAIN = 14f
    const val GRAB_MAX_SPEED = 6f
    const val RELEASE_MAX_SPEED = 3.5f
    const val THROW_SPEED = 3f
    const val THROW_HEIGHT_METERS = 0.45f
    const val SPAWN_MARGIN_METERS = 0.05f
    const val STRAY_MARGIN_METERS = 1f
    const val STRAY_HEIGHT_METERS = 6f
    const val GRAB_REACH_METERS = 0.035f
    const val MAX_PUSHERS = 22
    const val PUSHER_MAX_SPEED = 4f
    const val PUSHER_JUMP_METERS = 0.2f
    const val THROW_SCALE = 0.85f
    const val PICK_RANGE_METERS = 8f
    const val MIN_IMPACT_SPEED = 0.35f
    const val IMPACT_COOLDOWN_MS = 90L
    const val CUBE_HALF = 0.04f
    const val BALL_RADIUS = 0.04f
    const val CYLINDER_RADIUS = 0.035f
    const val CYLINDER_HALF_HEIGHT = 0.045f
    const val CONE_RADIUS = 0.045f
    const val CONE_HEIGHT = 0.09f
    private const val DENSITY = 900f

    fun halfHeight(shape: ToyShape, scale: Float): Float = scale * when (shape) {
        ToyShape.CUBE -> CUBE_HALF
        ToyShape.BALL -> BALL_RADIUS
        ToyShape.CYLINDER -> CYLINDER_HALF_HEIGHT
        ToyShape.CONE -> CONE_HEIGHT / 2f
    }

    fun mass(shape: ToyShape, scale: Float): Float {
        val volume = when (shape) {
            ToyShape.CUBE -> 8f * CUBE_HALF * CUBE_HALF * CUBE_HALF
            ToyShape.BALL -> 4f / 3f * PI * BALL_RADIUS * BALL_RADIUS * BALL_RADIUS
            ToyShape.CYLINDER -> PI * CYLINDER_RADIUS * CYLINDER_RADIUS * 2f * CYLINDER_HALF_HEIGHT
            ToyShape.CONE -> PI * CONE_RADIUS * CONE_RADIUS * CONE_HEIGHT / 3f
        }
        return DENSITY * volume * scale * scale * scale
    }

    fun restitution(shape: ToyShape): Float = if (shape == ToyShape.BALL) 0.62f else 0.28f

    fun scale(current: Float, factor: Float): Float = (current * factor).coerceIn(MIN_SCALE, MAX_SCALE)

    fun frameSeconds(elapsedMs: Long): Float = (elapsedMs / 1000f).coerceIn(0f, MAX_FRAME_SECONDS)

    private const val PI = 3.1415927f
}
