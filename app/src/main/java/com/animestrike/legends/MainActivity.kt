package com.animestrike.legends

import android.app.Activity
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import kotlin.math.cos
import kotlin.math.sin
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer

class MainActivity : Activity() {
    private lateinit var scene: Lobby3DView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
        val frame = FrameLayout(this)
        scene = Lobby3DView(this)
        frame.addView(scene, FrameLayout.LayoutParams(-1, -1))
        frame.addView(LobbyHud(this, scene), FrameLayout.LayoutParams(-1, -1))
        setContentView(frame)
    }
    override fun onResume() { super.onResume(); if (::scene.isInitialized) scene.onResume() }
    override fun onPause() { if (::scene.isInitialized) scene.onPause(); super.onPause() }
}

private class Lobby3DView(activity: Activity) : GLSurfaceView(activity) {
    @Volatile private var currentHero = 0
    var heroIndex: Int
        get() = currentHero
        set(value) { currentHero = value; renderer3d.selected = value }
    private val renderer3d = LobbyRenderer()
    fun rotateCamera(delta: Float) { renderer3d.cameraAngle += delta }
    fun showArsenal(show: Boolean) { renderer3d.arsenalMode = show }
    init {
        setEGLContextClientVersion(2)
        setRenderer(renderer3d)
        renderMode = RENDERMODE_CONTINUOUSLY
    }
}

private class LobbyHud(context: android.content.Context, private val scene: Lobby3DView) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val names = listOf("MELIODAS","ELIZABETH","BAN","KING","DIANE","GOWTHER","MERLIN","ESCANOR","ZELDRIS","ESTAROSSA")
    private var selected = 0
    private var arsenal = false
    private var lastX = 0f
    private fun box(c: Canvas,l:Float,t:Float,r:Float,b:Float,color:Int,rad:Float=10f) { paint.color=color; c.drawRoundRect(l,t,r,b,rad,rad,paint) }
    private fun label(c:Canvas,s:String,x:Float,y:Float,size:Float,color:Int,bold:Boolean=true) { paint.color=color; paint.textSize=size; paint.typeface=if(bold) android.graphics.Typeface.DEFAULT_BOLD else android.graphics.Typeface.DEFAULT; c.drawText(s,x,y,paint) }
    override fun onDraw(c:Canvas) {
        super.onDraw(c)
        val sx=width/900f; val sy=height/450f
        c.save(); c.scale(sx,sy)
        box(c,0f,0f,900f,55f,0xCC07111F.toInt(),0f)
        label(c,"ANIME STRIKE: LEGENDS",24f,32f,20f,Color.WHITE)
        label(c,"LOBBY 3D  /  TEMPORADA 01",26f,47f,8f,0xFF72DFFF.toInt())
        box(c,22f,83f,194f,310f,0xB90A1B2C.toInt())
        label(c,"MENU",38f,108f,12f,0xFF72DFFF.toInt())
        listOf("JOGAR","PERSONAGENS","ARSENAL","PETS","LOJA").forEachIndexed { i,s ->
            if((!arsenal && i==1) || (arsenal && i==2)) box(c,30f,119f+i*35f,186f,147f+i*35f,0xDD12658A.toInt(),7f)
            label(c,s,42f,140f+i*35f,11f,if(i==1) Color.WHITE else 0xFFD5E4F2.toInt())
        }
        label(c,"PET INICIAL",38f,282f,9f,0xFFFFD36B.toInt())
        label(c,"HAWK  •  DESBLOQUEADO",38f,298f,8f,Color.WHITE)
        box(c,690f,78f,876f,158f,0xC9091B2D.toInt())
        label(c,if(arsenal) "ARSENAL 3D" else "HERÓI EM DESTAQUE",706f,101f,9f,0xFF77DFFF.toInt())
        label(c,if(arsenal) "RIFLE DE ASSALTO" else names[selected],706f,128f,if(arsenal) 13f else 17f,Color.WHITE)
        label(c,if(arsenal) "TOQUE ARSENAL PARA VOLTAR" else "PERSONAGEM 3D",706f,145f,8f,0xFF62DDAA.toInt())
        box(c,700f,174f,875f,228f,0xFF087DA5.toInt(),9f)
        label(c,"JOGAR",773f,207f,18f,Color.WHITE)
        box(c,218f,378f,875f,447f,0xD9081424.toInt(),8f)
        label(c,"ESCOLHA SEU HERÓI",232f,395f,9f,0xFF8FAAC5.toInt())
        names.forEachIndexed { i,s ->
            val x=230f+i*64f
            box(c,x,402f,x+58f,440f,if(i==selected) 0xFF14769B.toInt() else 0xFF1B2B40.toInt(),6f)
            label(c,s.take(7),x+4f,426f,7f,Color.WHITE)
        }
        label(c,if(arsenal) "ARMAS • RIFLE / PISTOLA / ESPADA" else "ARRASTE A TELA PARA GIRAR A CÂMERA • HAWK",230f,365f,8f,0xFFB5C7DA.toInt())
        c.restore()
    }
    override fun onTouchEvent(e:MotionEvent):Boolean {
        if(e.action==MotionEvent.ACTION_DOWN) { lastX=e.x; return true }
        if(e.action==MotionEvent.ACTION_MOVE) { val dx=e.x-lastX; lastX=e.x; if(kotlin.math.abs(dx)>1f) scene.rotateCamera(dx/width*150f); return true }
        if(e.action==MotionEvent.ACTION_UP) {
            val x=e.x/(width/900f); val y=e.y/(height/450f)
            if(x in 20f..200f && y in 180f..235f) { arsenal=!arsenal; scene.showArsenal(arsenal); invalidate() }
            else if(y in 400f..450f && x>=225f && !arsenal) {
                val i=((x-230f)/64f).toInt()
                if(i in names.indices) { selected=i; scene.heroIndex=i; invalidate() }
            } else if(x in 690f..880f && y in 170f..235f && !arsenal) {
                android.widget.Toast.makeText(context,"Partidas ainda estão em desenvolvimento.",android.widget.Toast.LENGTH_SHORT).show()
            }
        }
        return true
    }
}

private class LobbyRenderer : GLSurfaceView.Renderer {
    private var program=0
    private var cube:FloatBuffer?=null
    private var sphere:FloatBuffer?=null
    private var cubeCount=0
    private var sphereCount=0
    private val projection=FloatArray(16); private val view=FloatArray(16)
    private val vp=FloatArray(16); private val model=FloatArray(16); private val mvp=FloatArray(16)
    @Volatile var selected=0
    private var angle=0f
    @Volatile var cameraAngle=0f
    @Volatile var arsenalMode=false
    private val vertexShader="attribute vec3 aPos; uniform mat4 uMVP; void main(){ gl_Position=uMVP*vec4(aPos,1.0); }"
    private val fragmentShader="precision mediump float; uniform vec4 uColor; void main(){ gl_FragColor=uColor; }"
    override fun onSurfaceCreated(gl:GL10?,config:EGLConfig?) {
        GLES20.glClearColor(0.025f,0.055f,0.10f,1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        program=link(vertexShader,fragmentShader)
        cube=buffer(cubeVertices()); cubeCount=cubeVertices().size/3
        val sv=sphereVertices(18,24); sphere=buffer(sv); sphereCount=sv.size/3
    }
    override fun onSurfaceChanged(gl:GL10?,w:Int,h:Int) {
        GLES20.glViewport(0,0,w,h); Matrix.perspectiveM(projection,0,48f,w.toFloat()/h.coerceAtLeast(1),0.1f,100f)
    }
    override fun onDrawFrame(gl:GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        angle+=0.25f
        val orbit=Math.toRadians(cameraAngle.toDouble())
        Matrix.setLookAtM(view,0,(sin(orbit)*8.8).toFloat(),3.2f,(cos(orbit)*8.8).toFloat(),0f,1.1f,0f,0f,1f,0f)
        Matrix.multiplyMM(vp,0,projection,0,view,0)
        GLES20.glUseProgram(program)
        // floor and illuminated circular-style stage
        drawCube(0f,-0.18f,0f,10f,0.25f,10f,0.10f,0.18f,0.27f)
        drawCube(0f,0.03f,0f,3.4f,0.16f,3.4f,0.06f,0.35f,0.48f)
        drawCube(0f,0.14f,0f,2.8f,0.12f,2.8f,0.08f,0.16f,0.24f)
        // distant futuristic structures
        for(i in -3..3) {
            drawCube(i*1.8f,0.65f,-3.3f,0.16f,1.3f,0.16f,0.08f,0.35f,0.52f)
            drawCube(i*1.8f,1.35f,-3.3f,0.5f,0.06f,0.5f,0.04f,0.22f,0.34f)
        }
        // character turntable: stylized low-poly 3D hero, not a flat portrait
        val colors=arrayOf(floatArrayOf(.08f,.72f,.62f),floatArrayOf(.82f,.65f,.78f),floatArrayOf(.65f,.12f,.2f),floatArrayOf(.2f,.45f,.8f),floatArrayOf(.62f,.38f,.68f),floatArrayOf(.75f,.52f,.3f),floatArrayOf(.35f,.22f,.62f),floatArrayOf(.9f,.55f,.12f),floatArrayOf(.28f,.12f,.2f),floatArrayOf(.5f,.38f,.65f))
        val col=colors[selected.coerceIn(0,9)]
        val rot=angle*0.45f
        drawSphere(0f,1.55f,0f,.39f,.48f,.34f,.92f,.75f,.62f,rot)
        drawSphere(0f,1.95f,0f,.43f,.42f,.38f,(col[0]*.65f).coerceAtMost(1f),(col[1]*.65f).coerceAtMost(1f),(col[2]*.65f).coerceAtMost(1f),rot)
        drawCube(0f,1.05f,0f,.72f,.72f,.38f,col[0],col[1],col[2],rot)
        drawSphere(-.48f,1.1f,0f,.19f,.48f,.2f,col[0],col[1],col[2],rot)
        drawSphere(.48f,1.1f,0f,.19f,.48f,.2f,col[0],col[1],col[2],rot)
        drawSphere(-.2f,.48f,0f,.2f,.48f,.22f,.12f,.16f,.22f,rot)
        drawSphere(.2f,.48f,0f,.2f,.48f,.22f,.12f,.16f,.22f,rot)
        // spiky hair silhouette and glowing eyes
        for(i in -2..2) drawSphere(i*.14f,2.27f+if (i % 2 == 0) 0.18f else 0.05f,0f,.13f,.27f,.13f,.08f,.09f,.12f,rot)
        drawSphere(-.15f,1.58f,.31f,.045f,.035f,.025f,.1f,.85f,1f,rot)
        drawSphere(.15f,1.58f,.31f,.045f,.035f,.025f,.1f,.85f,1f,rot)
        // Arsenal display: a simple 3D rifle built from solid geometry
        if(arsenalMode) {
            drawCube(0f,1.55f,.25f,1.45f,.13f,.14f,.16f,.19f,.23f, -18f)
            drawCube(.55f,1.55f,.25f,.62f,.09f,.09f,.10f,.13f,.17f, -18f)
            drawCube(-.48f,1.40f,.25f,.34f,.25f,.18f,.20f,.23f,.28f, -18f)
            drawCube(.02f,1.35f,.25f,.16f,.36f,.16f,.12f,.15f,.19f, -18f)
            drawCube(.05f,1.72f,.25f,.24f,.10f,.12f,.08f,.38f,.48f, -18f)
        }
        // Hawk companion hovering near the hero
        val hx=1.0f+cos(angle*.035f)*.12f
        drawSphere(hx,1.12f,.25f,.25f,.19f,.22f,.9f,.88f,.78f,0f)
        drawSphere(hx,1.28f,.28f,.17f,.15f,.16f,.92f,.9f,.82f,0f)
        drawSphere(hx-.12f,1.29f,.29f,.12f,.08f,.08f,.65f,.72f,.78f,angle)
        drawSphere(hx+.12f,1.29f,.29f,.12f,.08f,.08f,.65f,.72f,.78f,-angle)
        drawSphere(hx,1.25f,.43f,.07f,.04f,.06f,1f,.55f,.08f,0f)
    }
    private fun drawCube(x:Float,y:Float,z:Float,sx:Float,sy:Float,sz:Float,r:Float,g:Float,b:Float,rotation:Float=0f) {
        Matrix.setIdentityM(model,0); Matrix.translateM(model,0,x,y,z); Matrix.rotateM(model,0,rotation,0f,1f,0f); Matrix.scaleM(model,0,sx,sy,sz); draw(cube,cubeCount,model,r,g,b)
    }
    private fun drawSphere(x:Float,y:Float,z:Float,sx:Float,sy:Float,sz:Float,r:Float,g:Float,b:Float,rotation:Float) {
        Matrix.setIdentityM(model,0); Matrix.translateM(model,0,x,y,z); Matrix.rotateM(model,0,rotation,0f,1f,0f); Matrix.scaleM(model,0,sx,sy,sz); draw(sphere,sphereCount,model,r,g,b)
    }
    private fun draw(buf:FloatBuffer?,count:Int,m:FloatArray,r:Float,g:Float,b:Float) {
        if(buf==null) return
        Matrix.multiplyMM(mvp,0,vp,0,m,0)
        val pos=GLES20.glGetAttribLocation(program,"aPos")
        GLES20.glEnableVertexAttribArray(pos); GLES20.glVertexAttribPointer(pos,3,GLES20.GL_FLOAT,false,0,buf)
        GLES20.glUniformMatrix4fv(GLES20.glGetUniformLocation(program,"uMVP"),1,false,mvp,0)
        GLES20.glUniform4f(GLES20.glGetUniformLocation(program,"uColor"),r,g,b,1f)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,count)
        GLES20.glDisableVertexAttribArray(pos); buf.position(0)
    }
    private fun link(v:String,f:String):Int {
        fun compile(type:Int,src:String):Int { val s=GLES20.glCreateShader(type); GLES20.glShaderSource(s,src); GLES20.glCompileShader(s); return s }
        val p=GLES20.glCreateProgram(); GLES20.glAttachShader(p,compile(GLES20.GL_VERTEX_SHADER,v)); GLES20.glAttachShader(p,compile(GLES20.GL_FRAGMENT_SHADER,f)); GLES20.glLinkProgram(p); return p
    }
    private fun buffer(a:FloatArray):FloatBuffer { val b=ByteBuffer.allocateDirect(a.size*4).order(ByteOrder.nativeOrder()).asFloatBuffer(); b.put(a).position(0); return b }
    private fun cubeVertices():FloatArray {
        val v=floatArrayOf(-.5f,-.5f,.5f,.5f,-.5f,.5f,.5f,.5f,.5f,-.5f,-.5f,.5f,.5f,.5f,.5f,-.5f,.5f,.5f,-.5f,-.5f,-.5f,-.5f,.5f,-.5f,.5f,.5f,-.5f,-.5f,-.5f,-.5f,.5f,.5f,-.5f,-.5f,.5f,-.5f,-.5f,-.5f,.5f,-.5f,.5f,.5f,.5f,.5f,.5f,-.5f,-.5f,.5f,-.5f,.5f,.5f,.5f,.5f,-.5f,.5f,-.5f,-.5f,-.5f,.5f,-.5f,.5f,.5f,-.5f,.5f,-.5f,-.5f,.5f,.5f,.5f,-.5f,.5f,.5f)
        return v
    }
    private fun sphereVertices(lat:Int,lon:Int):FloatArray {
        val out=ArrayList<Float>()
        for(i in 0 until lat) { val a1=Math.PI*i/lat; val a2=Math.PI*(i+1)/lat
            for(j in 0 until lon) { val b1=2*Math.PI*j/lon; val b2=2*Math.PI*(j+1)/lon
                fun point(a:Double,b:Double) { out.add((sin(a)*cos(b)).toFloat()); out.add(cos(a).toFloat()); out.add((sin(a)*sin(b)).toFloat()) }
                point(a1,b1); point(a2,b1); point(a2,b2); point(a1,b1); point(a2,b2); point(a1,b2)
            }
        }
        return out.toFloatArray()
    }
}
