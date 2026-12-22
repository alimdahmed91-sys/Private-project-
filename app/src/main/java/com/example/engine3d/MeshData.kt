package com.example.engine3d

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class GpuMesh(
  val vboId: Int,
  val vertexCount: Int,
) {
  fun draw(shader: ShaderProgram) {
    if (vertexCount <= 0 || vboId == 0) return
    GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vboId)

    val stride = MeshBuilder.FLOATS_PER_VERTEX * 4
    GLES20.glEnableVertexAttribArray(shader.aPositionLoc)
    GLES20.glVertexAttribPointer(shader.aPositionLoc, 3, GLES20.GL_FLOAT, false, stride, 0)

    GLES20.glEnableVertexAttribArray(shader.aNormalLoc)
    GLES20.glVertexAttribPointer(shader.aNormalLoc, 3, GLES20.GL_FLOAT, false, stride, 3 * 4)

    GLES20.glEnableVertexAttribArray(shader.aColorLoc)
    GLES20.glVertexAttribPointer(shader.aColorLoc, 3, GLES20.GL_FLOAT, false, stride, 6 * 4)

    GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vertexCount)

    GLES20.glDisableVertexAttribArray(shader.aPositionLoc)
    GLES20.glDisableVertexAttribArray(shader.aNormalLoc)
    GLES20.glDisableVertexAttribArray(shader.aColorLoc)
    GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
  }

  fun dispose() {
    if (vboId != 0) {
      GLES20.glDeleteBuffers(1, intArrayOf(vboId), 0)
    }
  }
}

class MeshBuilder(initialCapacityFloats: Int = 8192) {
  private var data = FloatArray(initialCapacityFloats)
  private var count = 0

  fun clear() {
    count = 0
  }

  private fun ensureCapacity(extraFloats: Int) {
    if (count + extraFloats <= data.size) return
    var newCap = data.size * 2
    while (newCap < count + extraFloats) newCap *= 2
    data = data.copyOf(newCap)
  }

  fun vertex(x: Float, y: Float, z: Float, nx: Float, ny: Float, nz: Float, r: Float, g: Float, b: Float) {
    ensureCapacity(FLOATS_PER_VERTEX)
    data[count++] = x
    data[count++] = y
    data[count++] = z
    data[count++] = nx
    data[count++] = ny
    data[count++] = nz
    data[count++] = r
    data[count++] = g
    data[count++] = b
  }

  fun addTriangle(
    ax: Float, ay: Float, az: Float,
    bx: Float, by: Float, bz: Float,
    cx: Float, cy: Float, cz: Float,
    colorArgb: Int,
  ) {
    val ux = bx - ax
    val uy = by - ay
    val uz = bz - az
    val vx = cx - ax
    val vy = cy - ay
    val vz = cz - az
    var nx = uy * vz - uz * vy
    var ny = uz * vx - ux * vz
    var nz = ux * vy - uy * vx
    val len = sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(1e-5f)
    nx /= len
    ny /= len
    nz /= len

    val r = ((colorArgb shr 16) and 0xFF) / 255f
    val g = ((colorArgb shr 8) and 0xFF) / 255f
    val b = (colorArgb and 0xFF) / 255f

    vertex(ax, ay, az, nx, ny, nz, r, g, b)
    vertex(bx, by, bz, nx, ny, nz, r, g, b)
    vertex(cx, cy, cz, nx, ny, nz, r, g, b)
  }

  fun addQuad(
    ax: Float, ay: Float, az: Float,
    bx: Float, by: Float, bz: Float,
    cx: Float, cy: Float, cz: Float,
    dx: Float, dy: Float, dz: Float,
    colorArgb: Int,
  ) {
    addTriangle(ax, ay, az, bx, by, bz, cx, cy, cz, colorArgb)
    addTriangle(ax, ay, az, cx, cy, cz, dx, dy, dz, colorArgb)
  }

  fun addBox(cx: Float, cy: Float, cz: Float, sx: Float, sy: Float, sz: Float, colorArgb: Int) {
    val hx = sx * 0.5f
    val hy = sy * 0.5f
    val hz = sz * 0.5f
    val x0 = cx - hx
    val x1 = cx + hx
    val y0 = cy - hy
    val y1 = cy + hy
    val z0 = cz - hz
    val z1 = cz + hz

    // Front (+Z)
    addQuad(x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, colorArgb)
    // Back (-Z)
    addQuad(x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, colorArgb)
    // Left (-X)
    addQuad(x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, colorArgb)
    // Right (+X)
    addQuad(x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, colorArgb)
    // Top (+Y)
    addQuad(x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, colorArgb)
    // Bottom (-Y)
    addQuad(x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, colorArgb)
  }

  fun addGableRoof(cx: Float, baseY: Float, cz: Float, sx: Float, sy: Float, sz: Float, colorArgb: Int) {
    val hx = sx * 0.5f
    val hz = sz * 0.5f
    val topY = baseY + sy
    val x0 = cx - hx
    val x1 = cx + hx
    val z0 = cz - hz
    val z1 = cz + hz

    // Sloped sides
    addQuad(x0, baseY, z1, x1, baseY, z1, x1, topY, cz, x0, topY, cz, colorArgb)
    addQuad(x1, baseY, z0, x0, baseY, z0, x0, topY, cz, x1, topY, cz, colorArgb)
    // Gable ends
    addTriangle(x0, baseY, z0, x0, baseY, z1, x0, topY, cz, colorArgb)
    addTriangle(x1, baseY, z1, x1, baseY, z0, x1, topY, cz, colorArgb)
  }

  fun addCylinder(
    cx: Float,
    baseY: Float,
    cz: Float,
    radiusBottom: Float,
    radiusTop: Float,
    height: Float,
    segments: Int = 10,
    colorArgb: Int,
  ) {
    val topY = baseY + height
    for (i in 0 until segments) {
      val a0 = (2.0 * PI * i / segments).toFloat()
      val a1 = (2.0 * PI * (i + 1) / segments).toFloat()
      val c0 = cos(a0)
      val s0 = sin(a0)
      val c1 = cos(a1)
      val s1 = sin(a1)

      val bx0 = cx + c0 * radiusBottom
      val bz0 = cz + s0 * radiusBottom
      val bx1 = cx + c1 * radiusBottom
      val bz1 = cz + s1 * radiusBottom

      val tx0 = cx + c0 * radiusTop
      val tz0 = cz + s0 * radiusTop
      val tx1 = cx + c1 * radiusTop
      val tz1 = cz + s1 * radiusTop

      addQuad(bx0, baseY, bz0, bx1, baseY, bz1, tx1, topY, tz1, tx0, topY, tz0, colorArgb)
      addTriangle(cx, topY, cz, tx0, topY, tz0, tx1, topY, tz1, colorArgb)
    }
  }

  fun addCone(cx: Float, baseY: Float, cz: Float, radius: Float, height: Float, segments: Int = 10, colorArgb: Int) {
    val topY = baseY + height
    for (i in 0 until segments) {
      val a0 = (2.0 * PI * i / segments).toFloat()
      val a1 = (2.0 * PI * (i + 1) / segments).toFloat()
      val x0 = cx + cos(a0) * radius
      val z0 = cz + sin(a0) * radius
      val x1 = cx + cos(a1) * radius
      val z1 = cz + sin(a1) * radius
      addTriangle(x0, baseY, z0, x1, baseY, z1, cx, topY, cz, colorArgb)
      addTriangle(cx, baseY, cz, x1, baseY, z1, x0, baseY, z0, colorArgb)
    }
  }

  fun addSphere(cx: Float, cy: Float, cz: Float, radius: Float, rings: Int = 6, sectors: Int = 10, colorArgb: Int) {
    for (r in 0 until rings) {
      val theta0 = (PI * r / rings).toFloat()
      val theta1 = (PI * (r + 1) / rings).toFloat()
      val y0 = cy + cos(theta0) * radius
      val y1 = cy + cos(theta1) * radius
      val rr0 = sin(theta0) * radius
      val rr1 = sin(theta1) * radius

      for (s in 0 until sectors) {
        val phi0 = (2.0 * PI * s / sectors).toFloat()
        val phi1 = (2.0 * PI * (s + 1) / sectors).toFloat()

        val ax = cx + cos(phi0) * rr0
        val az = cz + sin(phi0) * rr0
        val bx = cx + cos(phi1) * rr0
        val bz = cz + sin(phi1) * rr0

        val cxp = cx + cos(phi1) * rr1
        val czp = cz + sin(phi1) * rr1
        val dx = cx + cos(phi0) * rr1
        val dz = cz + sin(phi0) * rr1

        addQuad(ax, y0, az, dx, y1, dz, cxp, y1, czp, bx, y0, bz, colorArgb)
      }
    }
  }

  fun uploadToGpu(): GpuMesh {
    val vertexCount = count / FLOATS_PER_VERTEX
    if (vertexCount == 0) return GpuMesh(0, 0)

    val buffer: FloatBuffer = ByteBuffer.allocateDirect(count * 4)
      .order(ByteOrder.nativeOrder())
      .asFloatBuffer()
    buffer.put(data, 0, count)
    buffer.position(0)

    val vboIds = IntArray(1)
    GLES20.glGenBuffers(1, vboIds, 0)
    GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vboIds[0])
    GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, count * 4, buffer, GLES20.GL_STATIC_DRAW)
    GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)

    return GpuMesh(vboIds[0], vertexCount)
  }

  companion object {
    const val FLOATS_PER_VERTEX = 9 // pos(3) + normal(3) + color(3)
  }
}
