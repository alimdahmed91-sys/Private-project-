package com.example.engine3d

import android.opengl.GLES20

class ShaderProgram {
  val programId: Int

  val uMvpMatrixLoc: Int
  val uModelMatrixLoc: Int
  val uSunDirLoc: Int
  val uSunColorLoc: Int
  val uAmbientColorLoc: Int
  val uFogColorLoc: Int
  val uFogStartLoc: Int
  val uFogEndLoc: Int
  val uEmissiveLoc: Int
  val uTintColorLoc: Int
  val uAlphaLoc: Int

  val aPositionLoc: Int
  val aNormalLoc: Int
  val aColorLoc: Int

  init {
    val vs = compileShader(GLES20.GL_VERTEX_SHADER, VERTEX_SHADER)
    val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, FRAGMENT_SHADER)
    programId = GLES20.glCreateProgram().also { id ->
      GLES20.glAttachShader(id, vs)
      GLES20.glAttachShader(id, fs)
      GLES20.glLinkProgram(id)
    }

    uMvpMatrixLoc = GLES20.glGetUniformLocation(programId, "uMvpMatrix")
    uModelMatrixLoc = GLES20.glGetUniformLocation(programId, "uModelMatrix")
    uSunDirLoc = GLES20.glGetUniformLocation(programId, "uSunDir")
    uSunColorLoc = GLES20.glGetUniformLocation(programId, "uSunColor")
    uAmbientColorLoc = GLES20.glGetUniformLocation(programId, "uAmbientColor")
    uFogColorLoc = GLES20.glGetUniformLocation(programId, "uFogColor")
    uFogStartLoc = GLES20.glGetUniformLocation(programId, "uFogStart")
    uFogEndLoc = GLES20.glGetUniformLocation(programId, "uFogEnd")
    uEmissiveLoc = GLES20.glGetUniformLocation(programId, "uEmissive")
    uTintColorLoc = GLES20.glGetUniformLocation(programId, "uTintColor")
    uAlphaLoc = GLES20.glGetUniformLocation(programId, "uAlpha")

    aPositionLoc = GLES20.glGetAttribLocation(programId, "aPosition")
    aNormalLoc = GLES20.glGetAttribLocation(programId, "aNormal")
    aColorLoc = GLES20.glGetAttribLocation(programId, "aColor")
  }

  fun use() {
    GLES20.glUseProgram(programId)
  }

  private fun compileShader(type: Int, source: String): Int {
    return GLES20.glCreateShader(type).also { shader ->
      GLES20.glShaderSource(shader, source)
      GLES20.glCompileShader(shader)
    }
  }

  companion object {
    private const val VERTEX_SHADER = """
      uniform mat4 uMvpMatrix;
      uniform mat4 uModelMatrix;
      attribute vec3 aPosition;
      attribute vec3 aNormal;
      attribute vec3 aColor;

      varying vec3 vColor;
      varying vec3 vWorldNormal;
      varying float vCamDist;

      void main() {
        vec4 worldPos = uModelMatrix * vec4(aPosition, 1.0);
        vec4 clipPos = uMvpMatrix * vec4(aPosition, 1.0);
        gl_Position = clipPos;
        vColor = aColor;
        vWorldNormal = normalize(mat3(uModelMatrix) * aNormal);
        vCamDist = clipPos.w;
      }
    """

    private const val FRAGMENT_SHADER = """
      precision mediump float;
      uniform vec3 uSunDir;
      uniform vec3 uSunColor;
      uniform vec3 uAmbientColor;
      uniform vec3 uFogColor;
      uniform float uFogStart;
      uniform float uFogEnd;
      uniform float uEmissive;
      uniform vec3 uTintColor;
      uniform float uAlpha;

      varying vec3 vColor;
      varying vec3 vWorldNormal;
      varying float vCamDist;

      void main() {
        vec3 n = normalize(vWorldNormal);
        float ndotl = max(dot(n, normalize(uSunDir)), 0.0);
        float hemi = 0.5 + 0.5 * n.y;
        vec3 baseColor = vColor * uTintColor;
        vec3 lit = baseColor * (uAmbientColor * (0.65 + 0.35 * hemi) + uSunColor * ndotl);
        lit = mix(lit, baseColor * 1.15, clamp(uEmissive, 0.0, 1.0));

        float fogFactor = clamp((vCamDist - uFogStart) / max(uFogEnd - uFogStart, 1.0), 0.0, 1.0);
        vec3 finalRgb = mix(lit, uFogColor, fogFactor);
        gl_FragColor = vec4(finalRgb, uAlpha);
      }
    """
  }
}
