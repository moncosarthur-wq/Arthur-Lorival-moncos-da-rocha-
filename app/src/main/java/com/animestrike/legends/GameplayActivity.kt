package com.animestrike.legends

import android.app.Activity
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.widget.FrameLayout
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

class GameplayActivity : Activity() {
    private lateinit var game: MatchView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = 5894 or 1024 or 4096
        val root = FrameLayout(this)
        game = MatchView(this)
        root.addView(game, FrameLayout.LayoutParams(-1,-1))
        root.addView(MatchHud(this,game), FrameLayout.LayoutParams(-1,-1))
        setContentView(root)
    }
    override fun onResume() { super.onResume(); if (::game.isInitialized) game.onResume() }
    override fun onPause() { if (::game.isInitialized) game.onPause(); super.onPause() }
}
private class MatchView(a:Activity) : GLSurfaceView(a) {
    val world = MatchRenderer()
    init { setEGLContextClientVersion(2); setRenderer(world); renderMode = RENDERMODE_CONTINUOUSLY }
    fun move(x:Float,y:Float) { world.moveX=x; world.moveZ=y }
    fun shoot() { world.shots++ }
}
private class MatchHud(c:android.content.Context, val game:MatchView) : View(c) {
    private val p=Paint(3)
    private var sx=0f; private var sy=0f; private var stick=false
    private fun circle(c:Canvas,x:Float,y:Float,r:Float,color:Int) { p.color=color; c.drawCircle(x,y,r,p) }
    override fun onDraw(c:Canvas) {
        val w=width.toFloat(); val h=height.toFloat(); val r=min(w,h)*.105f
        p.color=0xD9071728.toInt(); c.drawRoundRect(18f,16f,310f,86f,12f,12f,p)
        p.color=Color.WHITE; p.textSize=21f; p.typeface=Paint().typeface
        c.drawText("ANIME STRIKE • TREINO",32f,44f,p)
        p.textSize=15f; c.drawText("ABATES: ${game.world.kills}    DEMÔNIOS • GIGANTES/FADAS • ROBÔS",32f,68f,p)
        circle(c,w*.17f,h*.78f,r,0x665E9AB8)
        circle(c,w*.17f+sx*r*.58f,h*.78f+sy*r*.58f,r*.38f,0xDD8BDFFF.toInt())
        circle(c,w*.86f,h*.78f,min(w,h)*.085f,0xDDC33B36.toInt())
        p.color=Color.WHITE; p.textSize=19f; p.typeface=android.graphics.Typeface.DEFAULT_BOLD
        c.drawText("ATIRAR",w*.86f-36f,h*.78f+7f,p)
        p.textSize=13f; c.drawText("Arraste para andar • toque para atirar",w*.36f,h-25f,p)
    }
    override fun onTouchEvent(e:MotionEvent):Boolean {
        val bx=width*.17f; val by=height*.78f; val r=min(width,height)*.14f
        when(e.action) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                if(e.x<width*.48f && (stick || (e.x-bx)*(e.x-bx)+(e.y-by)*(e.y-by)<r*r*2)) {
                    stick=true; sx=((e.x-bx)/r).coerceIn(-1f,1f); sy=((e.y-by)/r).coerceIn(-1f,1f)
                    game.move(sx,sy); invalidate()
                } else if(e.action==MotionEvent.ACTION_DOWN && e.x>width*.70f && e.y>height*.52f) game.shoot()
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> { stick=false; sx=0f; sy=0f; game.move(0f,0f); invalidate(); return true }
        }
        return true
    }
}
private class MatchRenderer : GLSurfaceView.Renderer {
    @Volatile var moveX=0f; @Volatile var moveZ=0f; @Volatile var shots=0
    @Volatile var kills=0
    private var done=0; private val hp=intArrayOf(3,3,3,4,4,4,2,2)
    private val enemyX=FloatArray(8) { (it-3.5f)*1.65f }
    private val enemyZ=FloatArray(8) { if(it<2) -5.2f else if(it<6) -7.2f else -5.8f }
    private var lastFrameNs=0L
    private var px=0f; private var pz=0f; private var program=0; private var cube:FloatBuffer?=null
    private val proj=FloatArray(16); private val view=FloatArray(16); private val vp=FloatArray(16); private val model=FloatArray(16); private val mvp=FloatArray(16)
    override fun onSurfaceCreated(gl:GL10?,cfg:EGLConfig?) {
        GLES20.glClearColor(.035f,.07f,.11f,1f); GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        val v=shader(GLES20.GL_VERTEX_SHADER,"attribute vec3 a; uniform mat4 m; void main(){gl_Position=m*vec4(a,1.0);}")
        val f=shader(GLES20.GL_FRAGMENT_SHADER,"precision mediump float; uniform vec4 c; void main(){gl_FragColor=c;}")
        program=GLES20.glCreateProgram(); GLES20.glAttachShader(program,v); GLES20.glAttachShader(program,f); GLES20.glLinkProgram(program)
        cube=makeCube()
    }
    override fun onSurfaceChanged(gl:GL10?,w:Int,h:Int) { GLES20.glViewport(0,0,w,h); Matrix.perspectiveM(proj,0,55f,w.toFloat()/max(1,h),.1f,100f) }
    override fun onDrawFrame(gl:GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        val now=System.nanoTime()
        val dt=if(lastFrameNs==0L) 0.016f else ((now-lastFrameNs)/1_000_000_000f).coerceIn(0f,0.05f)
        lastFrameNs=now
        px=(px+moveX*2.1f*dt).coerceIn(-5f,5f); pz=(pz+moveZ*2.1f*dt).coerceIn(-5f,5f)
        // Inimigos só começam a perseguir quando detectam o jogador dentro do raio de visão.
        for(i in hp.indices) if(hp[i]>0) {
            val dx=px-enemyX[i]; val dz=pz-enemyZ[i]
            val distance=sqrt(dx*dx+dz*dz)
            val detected = if(i<6) distance<10f else shots>0 && distance<12f
            if(detected && distance>1.35f) {
                // Demônios e criaturas corrompidas reagem ao detectar o jogador.
                // Autômatos de Edimburgo só entram em combate depois que o jogador inicia um ataque.
                val speed=when { i<2 -> 1.05f; i<6 -> 0.78f; else -> 0.92f }
                enemyX[i]+=dx/distance*speed*dt
                enemyZ[i]+=dz/distance*speed*dt
            }
        }
        while(done<shots) { val t=hp.indexOfFirst{it>0}; if(t>=0){hp[t]--;if(hp[t]==0)kills++};done++ }
        Matrix.setLookAtM(view,0,px,3.1f,pz+6.5f,px,1f,pz-1.8f,0f,1f,0f); Matrix.multiplyMM(vp,0,proj,0,view,0)
        GLES20.glUseProgram(program)
        draw(0f,-.18f,0f,16f,.25f,18f,.12f,.19f,.24f)
        for(i in -4..4) draw(i*1.7f,.02f,-5f,.08f,.08f,8f,.08f,.25f,.32f)
        draw(px,.75f,pz,.62f,1.35f,.48f,.08f,.62f,.82f)
        draw(px,.22f,pz,.72f,.3f,.7f,.12f,.16f,.22f)
        // Inimigos provisórios feitos com primitivas 3D: demônios, gigantes/fadas corrompidos e autômatos.
        for(i in hp.indices) if(hp[i]>0) {
            val x=enemyX[i]
            val z=enemyZ[i]
            when {
                i<2 -> { // Demônios: corpo vermelho-escuro e chifres
                    draw(x,.72f,z,.68f,1.25f,.55f,.58f,.08f,.12f)
                    draw(x,1.48f,z,.55f,.48f,.52f,.78f,.12f,.12f)
                    draw(x-.23f,1.83f,z,.12f,.32f,.12f,.92f,.45f,.12f)
                    draw(x+.23f,1.83f,z,.12f,.32f,.12f,.92f,.45f,.12f)
                }
                i<6 -> { // Gigantes e fadas controlados: silhueta maior e aura violeta
                    draw(x,1.05f,z,1.12f,2.05f,.82f,.35f,.24f,.62f)
                    draw(x,2.22f,z,.78f,.72f,.72f,.55f,.38f,.78f)
                    draw(x-.72f,1.35f,z,.34f,1.45f,.38f,.48f,.32f,.72f)
                    draw(x+.72f,1.35f,z,.34f,1.45f,.38f,.48f,.32f,.72f)
                    if(i%2==1) {
                        draw(x-.65f,2.05f,z-.12f,.9f,.08f,.18f,.72f,.78f,.95f)
                        draw(x+.65f,2.05f,z-.12f,.9f,.08f,.18f,.72f,.78f,.95f)
                    }
                }
                else -> { // Soldados robóticos de Edimburgo
                    draw(x,.78f,z,.72f,1.38f,.62f,.38f,.48f,.55f)
                    draw(x,1.58f,z,.68f,.58f,.62f,.56f,.65f,.7f)
                    draw(x,1.62f,z-.33f,.32f,.12f,.08f,.98f,.22f,.12f)
                    draw(x-.48f,1.05f,z,.2f,.85f,.25f,.3f,.4f,.48f)
                    draw(x+.48f,1.05f,z,.2f,.85f,.25f,.3f,.4f,.48f)
                }
            }
        }
    }
    private fun draw(x:Float,y:Float,z:Float,sx:Float,sy:Float,sz:Float,r:Float,g:Float,b:Float) {
        val buf=cube?:return
        Matrix.setIdentityM(model,0); Matrix.translateM(model,0,x,y,z); Matrix.scaleM(model,0,sx,sy,sz); Matrix.multiplyMM(mvp,0,vp,0,model,0)
        val a=GLES20.glGetAttribLocation(program,"a"); GLES20.glEnableVertexAttribArray(a); GLES20.glVertexAttribPointer(a,3,GLES20.GL_FLOAT,false,0,buf)
        GLES20.glUniformMatrix4fv(GLES20.glGetUniformLocation(program,"m"),1,false,mvp,0); GLES20.glUniform4f(GLES20.glGetUniformLocation(program,"c"),r,g,b,1f)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,36); GLES20.glDisableVertexAttribArray(a); buf.position(0)
    }
    private fun shader(type:Int,s:String):Int { val id=GLES20.glCreateShader(type); GLES20.glShaderSource(id,s); GLES20.glCompileShader(id); return id }
    private fun makeCube():FloatBuffer {
        val v=floatArrayOf(
        -.5f,-.5f,.5f,.5f,-.5f,.5f,.5f,.5f,.5f,-.5f,-.5f,.5f,.5f,.5f,.5f,-.5f,.5f,.5f,
        .5f,-.5f,-.5f,-.5f,-.5f,-.5f,-.5f,.5f,-.5f,.5f,-.5f,-.5f,-.5f,.5f,-.5f,.5f,.5f,-.5f,
        -.5f,-.5f,-.5f,-.5f,-.5f,.5f,-.5f,.5f,.5f,-.5f,-.5f,-.5f,-.5f,.5f,.5f,-.5f,.5f,-.5f,
        .5f,-.5f,.5f,.5f,-.5f,-.5f,.5f,.5f,-.5f,.5f,-.5f,.5f,.5f,.5f,-.5f,.5f,.5f,.5f,
        -.5f,.5f,.5f,.5f,.5f,.5f,.5f,.5f,-.5f,-.5f,.5f,.5f,.5f,.5f,-.5f,-.5f,.5f,-.5f,
        -.5f,-.5f,-.5f,.5f,-.5f,-.5f,.5f,-.5f,.5f,-.5f,-.5f,-.5f,.5f,-.5f,.5f,-.5f,-.5f,.5f)
        return ByteBuffer.allocateDirect(v.size*4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply{put(v);position(0)}
    }
}
