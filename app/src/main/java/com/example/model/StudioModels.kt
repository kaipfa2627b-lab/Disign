package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonViolet

enum class AuraTone(
    val key: String,
    val label: String,
    val primaryColor: Color,
    val secondaryColor: Color
) {
    SPECTRUM("SPECTRUM", "Spektrum", NeonCyan, NeonMagenta),
    MAGENTA("MAGENTA", "Magenta", NeonMagenta, NeonViolet),
    AMBER("AMBER", "Amber", NeonAmber, NeonMagenta),
    EMERALD("EMERALD", "Smaragd", NeonEmerald, NeonCyan),
    CYAN("CYAN", "Cyan", NeonCyan, NeonViolet),
    VIOLET("VIOLET", "Violett", NeonViolet, NeonMagenta);

    companion object {
        fun fromKey(raw: String): AuraTone =
            entries.firstOrNull { it.key == raw } ?: SPECTRUM
    }
}

enum class IconFrameStyle(
    val key: String,
    val label: String
) {
    NEON_GLASS("NEON_GLASS", "Neon Glass"),
    CHROME_BADGE("CHROME_BADGE", "Chrom Badge"),
    MINIMAL_GLOW("MINIMAL_GLOW", "Minimal Glow");

    companion object {
        fun fromKey(raw: String): IconFrameStyle =
            entries.firstOrNull { it.key == raw } ?: NEON_GLASS
    }
}

data class CharacterVoiceProfile(
    val voiceName: String,
    val geminiVoiceName: String,
    val speakingStyleHint: String,
    val pitch: Float,
    val speechRate: Float,
    val voiceIndexHint: Int,
    val introLine: String,
    val exitLine: String,
    val roamLines: List<String>
)

data class CharacterProfile(
    val id: String,
    val name: String,
    val role: String,
    val tagline: String,
    val bio: String,
    val accentColor: Color,
    val traits: List<String>,
    @DrawableRes val drawableRes: Int,
    val voiceProfile: CharacterVoiceProfile
)

data class DesignIconSpec(
    val id: String,
    val title: String,
    val category: String,
    val accentColor: Color,
    @DrawableRes val drawableRes: Int
)

object StudioCatalog {
    val characters: List<CharacterProfile> = listOf(
        CharacterProfile(
            id = "shankzz",
            name = "Shankzz",
            role = "Smoke Headliner",
            tagline = "Original Street-Mascot im Regenbogen-Nebel",
            bio = "Das Herz des Studios: freigestellt ohne störenden Rahmen schwebt Shankzz direkt über der App, läuft in 3D zu jedem Ziel und erklärt mit seiner coolen Bass-Stimme alle Funktionen.",
            accentColor = NeonCyan,
            traits = listOf("Lead Mascot", "3D-Walk", "Deep Bass"),
            drawableRes = R.drawable.char_shankzz,
            voiceProfile = CharacterVoiceProfile(
                voiceName = "Street Bass",
                geminiVoiceName = "Fenrir",
                speakingStyleHint = "Lässig, tief & markant",
                pitch = 0.84f,
                speechRate = 0.94f,
                voiceIndexHint = 0,
                introLine = "Yo, ich bin Shankzz! Ich führe dich direkt über die zweite Ebene.",
                exitLine = "Hier beendest du die App, wenn du auf das X drückst.",
                roamLines = listOf(
                    "Ich checke kurz alle Buttons auf deinem Bildschirm.",
                    "Tippe irgendwo hin, dann laufe ich direkt dorthin!",
                    "Hier oben links beim X kannst du jederzeit beenden."
                )
            )
        ),
        CharacterProfile(
            id = "cone",
            name = "Bone Cone",
            role = "Graffiti Architect",
            tagline = "Präzise Konturen & Street-Tagging",
            bio = "Zuständig für markante Vektor-Outlines, klare Street-Badges und direkte Wegweiser auf der zweiten Ebene.",
            accentColor = NeonAmber,
            traits = listOf("Outlines", "3D-Walk", "Gritty Tone"),
            drawableRes = R.drawable.char_cone,
            voiceProfile = CharacterVoiceProfile(
                voiceName = "Graffiti Grit",
                geminiVoiceName = "Orus",
                speakingStyleHint = "Direkt, kraftvoll & klar",
                pitch = 0.96f,
                speechRate = 1.03f,
                voiceIndexHint = 1,
                introLine = "Bone Cone am Start! Sag mir einfach, was ich dir zeigen soll.",
                exitLine = "Hier beendest du die App, wenn du auf das X drückst.",
                roamLines = listOf(
                    "Konturen sitzen, ich patrouilliere über dein Layout!",
                    "Jeder Button lässt sich direkt mit meinem Zeigearm anvisieren."
                )
            )
        ),
        CharacterProfile(
            id = "blub",
            name = "Blub",
            role = "Liquid Synth",
            tagline = "Organische Formen & Glow-Übergänge",
            bio = "Schwebt geschmeidig durch den Neon-Nebel, zeigt sanft auf Bedienelemente und erklärt alles in ruhiger Synth-Stimme.",
            accentColor = NeonEmerald,
            traits = listOf("Smooth Flow", "3D-Walk", "Calm Synth"),
            drawableRes = R.drawable.char_blub,
            voiceProfile = CharacterVoiceProfile(
                voiceName = "Liquid Wave",
                geminiVoiceName = "Aoede",
                speakingStyleHint = "Sanft, ruhig & fließend",
                pitch = 1.15f,
                speechRate = 0.90f,
                voiceIndexHint = 2,
                introLine = "Hallo! Ich bin Blub und gleite ganz entspannt über deine App.",
                exitLine = "Hier beendest du die App, wenn du auf das X drückst.",
                roamLines = listOf(
                    "Schau, wie weich die zweite Ebene über allem schwebt.",
                    "Ich bin bereit für deine nächsten Erklärungen!"
                )
            )
        ),
        CharacterProfile(
            id = "spark",
            name = "Spark",
            role = "Energy Trigger",
            tagline = "High-Voltage Akzente & Motion",
            bio = "Flitzt blitzschnell über den ganzen Bildschirm, weist mit voller Energie auf Aktionen hin und spricht mit spritziger Tempo-Stimme.",
            accentColor = NeonMagenta,
            traits = listOf("High-Voltage", "3D-Walk", "Fast Voice"),
            drawableRes = R.drawable.char_spark,
            voiceProfile = CharacterVoiceProfile(
                voiceName = "High-Voltage",
                geminiVoiceName = "Puck",
                speakingStyleHint = "Lebendig, spritzig & dynamisch",
                pitch = 1.30f,
                speechRate = 1.14f,
                voiceIndexHint = 3,
                introLine = "Zack! Spark ist da – volle Energie für deine Screen-Tour!",
                exitLine = "Hier beendest du die App, wenn du auf das X drückst.",
                roamLines = listOf(
                    "Tempo hoch! Wohin soll ich als Nächstes laufen?",
                    "Volle Spannung auf der zweiten Ebene!"
                )
            )
        ),
        CharacterProfile(
            id = "mouse",
            name = "Klick Mouse",
            role = "Pixel Tactician",
            tagline = "Feintuning, Raster & Icon-Schliff",
            bio = "Überwacht jedes UI-Ziel pixelgenau, zielt mit dem Zeigearm auf Buttons und meldet sich mit heller, klarer Stimme.",
            accentColor = NeonViolet,
            traits = listOf("Pixel Aim", "3D-Walk", "Crisp Voice"),
            drawableRes = R.drawable.char_mouse,
            voiceProfile = CharacterVoiceProfile(
                voiceName = "Crisp Soprano",
                geminiVoiceName = "Kore",
                speakingStyleHint = "Hell, präzise & artikuliert",
                pitch = 1.44f,
                speechRate = 1.07f,
                voiceIndexHint = 4,
                introLine = "Klick Mouse bereit! Ich treffe jeden Button auf den Pixel genau.",
                exitLine = "Hier beendest du die App, wenn du auf das X drückst.",
                roamLines = listOf(
                    "Alle Touch-Targets geprüft und markiert!",
                    "Tippe auf ein Ziel und ich zeige sofort darauf."
                )
            )
        ),
        CharacterProfile(
            id = "edge",
            name = "Edge",
            role = "Vault Guardian",
            tagline = "Datenschutz, Regeln & Cloud-Sync",
            bio = "Wacht souverän über Sicherheit und App-Kontrolle, läuft ruhig zu wichtigen System-Buttons und erklärt sie mit tiefer Stimme.",
            accentColor = NeonCyan,
            traits = listOf("Zero-Trust", "3D-Walk", "Deep Baritone"),
            drawableRes = R.drawable.char_edge,
            voiceProfile = CharacterVoiceProfile(
                voiceName = "Vault Baritone",
                geminiVoiceName = "Charon",
                speakingStyleHint = "Ruhig, tief & souverän",
                pitch = 0.72f,
                speechRate = 0.87f,
                voiceIndexHint = 5,
                introLine = "Edge hier. Ich zeige dir jede wichtige Kontrollfunktion der App.",
                exitLine = "Hier beendest du die App, wenn du auf das X drückst.",
                roamLines = listOf(
                    "Alles unter Kontrolle auf beiden Ebenen.",
                    "Bereit für deinen nächsten Sicherheits-Hinweis."
                )
            )
        )
    )

    val icons: List<DesignIconSpec> = listOf(
        DesignIconSpec("beats", "Beats", "Sound", NeonCyan, R.drawable.ic_design_beats),
        DesignIconSpec("spray", "Spray", "Art", NeonMagenta, R.drawable.ic_design_spray),
        DesignIconSpec("snap", "Snap", "Capture", NeonAmber, R.drawable.ic_design_snap),
        DesignIconSpec("crew", "Crew", "Team", NeonEmerald, R.drawable.ic_design_crew),
        DesignIconSpec("clock", "Clock", "Timing", NeonViolet, R.drawable.ic_design_clock),
        DesignIconSpec("vault", "Vault", "Sync", NeonCyan, R.drawable.ic_design_vault),
        DesignIconSpec("arcade", "Arcade", "Play", NeonMagenta, R.drawable.ic_design_arcade),
        DesignIconSpec("radar", "Radar", "Signal", NeonEmerald, R.drawable.ic_design_radar),
        DesignIconSpec("spark", "Spark", "FX", NeonAmber, R.drawable.ic_design_spark),
        DesignIconSpec("gallery", "Gallery", "Art", NeonViolet, R.drawable.ic_design_gallery),
        DesignIconSpec("browser", "Browser", "Web", NeonCyan, R.drawable.ic_design_browser),
        DesignIconSpec("gear", "Studio", "Setup", NeonMagenta, R.drawable.ic_design_gear)
    )

    fun characterById(id: String): CharacterProfile =
        characters.firstOrNull { it.id == id } ?: characters.first()

    fun iconById(id: String): DesignIconSpec =
        icons.firstOrNull { it.id == id } ?: icons.first()
}
