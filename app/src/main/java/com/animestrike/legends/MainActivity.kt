package com.animestrike.legends

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import kotlin.math.min

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility =
            (View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
             View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
             View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION)
        setContentView(LobbyView(this))
    }
}

private data class Hero(
    val name: String,
    val title: String,
    val power: String,
    val color: Int,
    val hair: Int
)

private class LobbyView(activity: Activity) : View(activity) {
    private val heroes = listOf(
        Hero("Meliodas", "CAPITÃO DOS SETE PECADOS", "PODER: DEMONÍACO", Color.rgb(56, 190, 170), 0),
        Hero("Elizabeth", "PRINCESA DE LIONES", "PODER: CURA E LUZ", Color.rgb(235, 190, 220), 1),
        Hero("Ban", "A RAPOSA DA GANÂNCIA", "PODER: ROUBO", Color.rgb(190, 65, 80), 2),
        Hero("King", "O URSO DA PREGUIÇA", "PODER: ESPÍRITO SAGRADO", Color.rgb(80, 150, 220), 3),
        Hero("Diane", "A SERPENTE DA INVEJA", "PODER: CRIAÇÃO", Color.rgb(190, 125, 190), 4),
        Hero("Gowther", "O BODE DA LUXÚRIA", "PODER: INVASÃO", Color.rgb(220, 170, 120), 5),
        Hero("Merlin", "O JABALI DA GULA", "PODER: INFINITO", Color.rgb(100, 100, 190), 6),
        Hero("Escanor", "O LEÃO DO ORGULHO", "PODER: SOLAR", Color.rgb(220, 145, 55), 7),
        Hero("Zeldris", "LÍDER DOS DEZ MANDAMENTOS", "PODER: DEMONÍACO", Color.rgb(150, 55, 75), 8),
        Hero("Estarossa", "UM DOS DEZ MANDAMENTOS", "PODER: DEMONÍACO", Color.rgb(105, 85, 145), 9)
    )
    private var selected = 0
    private var message = "PERSONAGEM SELECIONADO"
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val scaleW get() = width / 900f
    private val scaleH get() = height / 450f

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.save()
        canvas.scale(scaleW, scaleH)
        drawBackground(canvas)
        drawHeader(canvas)
        drawLeftMenu(canvas)
        drawHero(canvas, heroes[selected])
        drawBottomRoster(canvas)
        drawFooter(canvas)
        canvas.restore()
    }

    private fun paint(color: Int, size: Float = 1f, bold: Boolean = false): Paint {
        p.color = color
        p.textSize = size
        p.typeface = if (bold) android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
                     else android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL)
        p.style = Paint.Style.FILL
        p.shader = null
        return p
    }

    private fun rect(c: Canvas, l: Float, t: Float, r: Float, b: Float, color: Int, radius: Float = 0f) {
        c.drawRoundRect(l, t, r, b, radius, radius, paint(color))
    }

    private fun text(c: Canvas, value: String, x: Float, y: Float, size: Float, color: Int, bold: Boolean = false) {
        c.drawText(value, x, y, paint(color, size, bold))
    }

    private fun drawBackground(c: Canvas) {
        p.shader = android.graphics.LinearGradient(0f, 0f, 900f, 450f,
            intArrayOf(Color.rgb(8, 14, 29), Color.rgb(19, 31, 53), Color.rgb(7, 12, 25)),
            null, android.graphics.Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, 900f, 450f, p)
        p.shader = null
        for (i in 0..7) rect(c, 0f, 55f + i * 48f, 900f, 56f + i * 48f, 0x1237BDF8.toInt(), 0f)
        rect(c, 0f, 0f, 900f, 58f, 0xDD080D19.toInt())
        rect(c, 0f, 365f, 900f, 450f, 0xEE080D19.toInt())
    }

    private fun drawHeader(c: Canvas) {
        text(c, "ANIME STRIKE: LEGENDS", 26f, 34f, 22f, Color.WHITE, true)
        text(c, "LOBBY  /  SELEÇÃO DE HERÓIS", 27f, 49f, 9f, 0xFF65D8FF.toInt(), true)
        text(c, "NÍVEL 01", 755f, 27f, 11f, Color.WHITE, true)
        rect(c, 748f, 34f, 865f, 39f, 0xFF34445C.toInt(), 3f)
        rect(c, 748f, 34f, 785f, 39f, 0xFF32C7F4.toInt(), 3f)
    }

    private fun drawLeftMenu(c: Canvas) {
        rect(c, 20f, 82f, 205f, 335f, 0xB8152237.toInt(), 12f)
        text(c, "MENU PRINCIPAL", 36f, 108f, 12f, 0xFF75DFFF.toInt(), true)
        val items = listOf("JOGAR", "PERSONAGENS", "ARSENAL", "PETS", "LOJA")
        items.forEachIndexed { i, label ->
            val y = 139f + i * 37f
            val active = i == 1
            if (active) rect(c, 29f, y - 19f, 195f, y + 8f, 0xFF146184.toInt(), 7f)
            text(c, label, 43f, y, 12f, if (active) Color.WHITE else 0xFFB7C6D8.toInt(), active)
        }
        text(c, "PET INICIAL", 37f, 303f, 9f, 0xFFFFD36B.toInt(), true)
        text(c, "HAWK  •  DESBLOQUEADO", 37f, 319f, 9f, Color.WHITE)
    }

    private fun drawHero(c: Canvas, hero: Hero) {
        text(c, "HERÓI EM DESTAQUE", 247f, 91f, 10f, 0xFF8FA8C5.toInt(), true)
        text(c, hero.name.uppercase(), 247f, 125f, 29f, Color.WHITE, true)
        text(c, hero.title, 249f, 145f, 10f, 0xFF6DDCFF.toInt(), true)
        text(c, hero.power, 249f, 164f, 11f, 0xFFFFD36B.toInt(), true)
        // Original vector-style stand-in portrait; replace with licensed character art later.
        val cx = 520f
        rect(c, 420f, 175f, 626f, 353f, 0x443B8CC8.toInt(), 20f)
        p.shader = android.graphics.RadialGradient(cx, 260f, 115f,
            intArrayOf(0x6654CFFF.toInt(), 0x0034AADD.toInt()), null, android.graphics.Shader.TileMode.CLAMP)
        c.drawCircle(cx, 258f, 115f, p)
        p.shader = null
        drawAvatar(c, cx, 265f, hero)
        text(c, "VISUAL DE PROTÓTIPO", 457f, 346f, 8f, 0xFF9FB1C8.toInt(), true)
        rect(c, 666f, 245f, 858f, 300f, 0xDD14243A.toInt(), 10f)
        text(c, "SEU PERSONAGEM", 681f, 267f, 9f, 0xFF8FA8C5.toInt(), true)
        text(c, hero.name, 681f, 288f, 17f, Color.WHITE, true)
        text(c, "SELECIONADO", 681f, 316f, 9f, 0xFF5BE0A3.toInt(), true)
    }

    private fun drawAvatar(c: Canvas, x: Float, y: Float, hero: Hero) {
        val skin = Color.rgb(245, 202, 170)
        // shoulders and outfit
        val body = Path().apply {
            moveTo(x - 63f, y + 80f); lineTo(x - 48f, y + 22f)
            lineTo(x - 22f, y + 7f); lineTo(x + 22f, y + 7f)
            lineTo(x + 48f, y + 22f); lineTo(x + 63f, y + 80f); close()
        }
        c.drawPath(body, paint(hero.color))
        c.drawCircle(x, y - 25f, 38f, paint(skin))
        c.drawOval(x - 41f, y - 71f, x + 41f, y - 3f, paint(hero.hairColor()))
        // hair spikes
        for (i in -2..2) {
            val spike = Path().apply {
                moveTo(x + i * 15f - 12f, y - 48f)
                lineTo(x + i * 15f, y - 88f - (if (i % 2 == 0) 8f else 0f))
                lineTo(x + i * 15f + 13f, y - 47f)
                close()
            }
            c.drawPath(spike, paint(hero.hairColor()))
        }
        c.drawCircle(x - 13f, y - 24f, 3f, paint(Color.DKGRAY))
        c.drawCircle(x + 13f, y - 24f, 3f, paint(Color.DKGRAY))
        rect(c, x - 15f, y - 5f, x + 15f, y - 2f, 0xFF9C5149.toInt(), 2f)
        rect(c, x - 48f, y + 27f, x + 48f, y + 34f, 0x55FFFFFF.toInt(), 3f)
    }

    private fun Hero.hairColor(): Int = when (hair) {
        0 -> Color.rgb(35, 38, 43)
        1 -> Color.rgb(245, 225, 185)
        2 -> Color.rgb(225, 225, 230)
        3 -> Color.rgb(80, 65, 55)
        4 -> Color.rgb(180, 145, 105)
        5 -> Color.rgb(225, 205, 175)
        6 -> Color.rgb(95, 65, 125)
        7 -> Color.rgb(235, 185, 65)
        8 -> Color.rgb(35, 25, 35)
        else -> Color.rgb(185, 160, 190)
    }

    private fun drawBottomRoster(c: Canvas) {
        text(c, "ESCOLHA SEU PERSONAGEM", 230f, 390f, 10f, 0xFF9FB4CE.toInt(), true)
        val start = 230f
        heroes.forEachIndexed { i, hero ->
            val x = start + i * 64f
            val active = i == selected
            rect(c, x, 400f, x + 58f, 440f, if (active) 0xFF17658A.toInt() else 0xFF17243A.toInt(), 6f)
            c.drawCircle(x + 29f, 416f, 8f, paint(hero.color))
            text(c, hero.name.take(7), x + 4f, 434f, 7f, Color.WHITE, active)
        }
    }

    private fun drawFooter(c: Canvas) {
        rect(c, 706f, 82f, 866f, 130f, 0xFF17658A.toInt(), 9f)
        text(c, "INICIAR", 751f, 111f, 16f, Color.WHITE, true)
        text(c, message, 230f, 355f, 9f, 0xFF66DDAA.toInt(), true)
        text(c, "PROTÓTIPO • PERSONAGENS E INTERFACE EM DESENVOLVIMENTO", 230f, 372f, 8f, 0xFF71849D.toInt())
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_UP) {
            val x = event.x / scaleW
            val y = event.y / scaleH
            if (y in 396f..450f && x >= 225f) {
                val index = ((x - 230f) / 64f).toInt()
                if (index in heroes.indices) {
                    selected = index
                    message = "${heroes[selected].name.uppercase()} SELECIONADO"
                    invalidate()
                }
            } else if (x in 700f..875f && y in 75f..140f) {
                Toast.makeText(context, "Lobby de teste: partida ainda será implementada.", Toast.LENGTH_SHORT).show()
            } else if (x in 20f..205f && y in 115f..190f) {
                selected = 0
                message = "MELIODAS SELECIONADO"
                invalidate()
            }
        }
        return true
    }
}
