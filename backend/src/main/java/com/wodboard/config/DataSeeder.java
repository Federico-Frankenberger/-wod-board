package com.wodboard.config;

import com.wodboard.entity.BloqueWod;
import com.wodboard.entity.Usuario;
import com.wodboard.entity.Wod;
import com.wodboard.entity.WodCompletado;
import com.wodboard.enums.Escala;
import com.wodboard.enums.EstadoEjecucion;
import com.wodboard.enums.Rol;
import com.wodboard.enums.TipoWod;
import com.wodboard.repository.UsuarioRepository;
import com.wodboard.repository.WodCompletadoRepository;
import com.wodboard.repository.WodRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private final UsuarioRepository usuarioRepository;
    private final WodRepository wodRepository;
    private final WodCompletadoRepository wodCompletadoRepository;
    private final PasswordEncoder encoder;

    @Override
    public void run(ApplicationArguments args) {
        if (usuarioRepository.count() > 0) {
            return;
        }

        // ── Usuarios ──────────────────────────────────────────────────────────

        Usuario coach = save(atleta("Carlos Coach", "coach@wodboard.com", "coach1234", Rol.COACH));

        Usuario ana       = save(atleta("Ana García",         "ana@wodboard.com",       "atleta1234", Rol.ATLETA));
        Usuario bruno     = save(atleta("Bruno López",        "bruno@wodboard.com",     "atleta1234", Rol.ATLETA));
        Usuario maria     = save(atleta("María Fernández",    "maria@wodboard.com",     "atleta1234", Rol.ATLETA));
        Usuario diego     = save(atleta("Diego Ramírez",      "diego@wodboard.com",     "atleta1234", Rol.ATLETA));
        Usuario sofia     = save(atleta("Sofía Martínez",     "sofia@wodboard.com",     "atleta1234", Rol.ATLETA));
        Usuario lucas     = save(atleta("Lucas Pérez",        "lucas@wodboard.com",     "atleta1234", Rol.ATLETA));
        Usuario valentina = save(atleta("Valentina Torres",   "valentina@wodboard.com", "atleta1234", Rol.ATLETA));
        Usuario nicolas   = save(atleta("Nicolás Rodríguez",  "nicolas@wodboard.com",   "atleta1234", Rol.ATLETA));
        Usuario camila    = save(atleta("Camila González",    "camila@wodboard.com",    "atleta1234", Rol.ATLETA));
        Usuario mateo     = save(atleta("Mateo Sánchez",      "mateo@wodboard.com",     "atleta1234", Rol.ATLETA));
        Usuario julia     = save(atleta("Julia Herrera",      "julia@wodboard.com",     "atleta1234", Rol.ATLETA));
        Usuario sebastian = save(atleta("Sebastián Castro",   "sebastian@wodboard.com", "atleta1234", Rol.ATLETA));

        // ── WODs con bloques ──────────────────────────────────────────────────

        LocalDate hoy = LocalDate.now();

        // ── Día -5: Cindy (AMRAP) ─────────────────────────────────────────────
        Wod cindy = Wod.builder()
                .nombre("Cindy").diaSemana(ds(hoy.minusDays(5))).fecha(hoy.minusDays(5)).tipo(TipoWod.AMRAP).build();
        cindy.getBloques().add(bloque(cindy, 1, "Warm Up", TipoWod.OTRO,
                "2 rondas:\n- 200m trote suave\n- 10 Arm circles (adelante y atrás)\n- 10 Hip circles\n- 10 Air Squats profundos\n- 5 Inchworm\n\nDuración: 8 minutos",
                "Activar glúteos y hombros antes del AMRAP. Trote muy suave, no acelerar."));
        cindy.getBloques().add(bloque(cindy, 2, "Skill – Kipping Pull-up", TipoWod.OTRO,
                "Práctica de Kipping Pull-up – 12 minutos:\n- 3 series x 8 rep Kipping Swing\n- 3 series x 5 rep Kipping Pull-up\n\nScaled: 3x8 Band Pull-ups",
                "Para el AMRAP de hoy el pull-up es clave. Si ya tenés el kipping, trabajá la eficiencia del ciclo. Invertir tiempo aquí vale."));
        cindy.getBloques().add(bloque(cindy, 3, "WOD – Cindy", TipoWod.AMRAP,
                "AMRAP 20 minutos:\n- 5 Pull-ups\n- 10 Push-ups\n- 15 Air Squats\n\nScaled: 5 Ring Rows, 10 Knee Push-ups, 15 Air Squats\n\nObjetivo: 15+ rondas RX / 12+ rondas Scaled",
                "Mantener ritmo constante. Estrategia: unbroken los primeros 10 min, luego gestionar. Anotar rondas completas + reps extra."));
        cindy.getBloques().add(bloque(cindy, 4, "Movilidad", TipoWod.OTRO,
                "Estiramiento post WOD:\n- Pigeon Stretch: 2 min cada lado\n- Doorway Stretch: 2 min\n- Foam Roll de espalda alta y glúteos\n\nDuración: 8 minutos",
                null));
        wodRepository.save(cindy);

        // ── Día -4: Fran (FOR_TIME) ───────────────────────────────────────────
        Wod fran = Wod.builder()
                .nombre("Fran").diaSemana(ds(hoy.minusDays(4))).fecha(hoy.minusDays(4)).tipo(TipoWod.FOR_TIME).build();
        fran.getBloques().add(bloque(fran, 1, "Warm Up", TipoWod.OTRO,
                "2 rondas:\n- 400m trote\n- 10 OHS con PVC\n- 10 Pull-ups (o ring rows)\n- 10 Push Press con PVC\n\nDuración: 10 minutos",
                "Fran tiene Thrusters: movilidad de cadera, hombros y muñecas es clave. PVC OHS para activar overhead."));
        fran.getBloques().add(bloque(fran, 2, "Fuerza – Strict Press", TipoWod.OTRO,
                "Press de Hombros (Strict Press):\n5-5-5-3-3\n\nCarga sugerida: 60-65-70-75-80% del 1RM\nDescanso: 2 min entre series",
                "Foco: core activado, glúteos apretados, no hiperextender lumbar. Establecer 1RM si es la primera vez."));
        fran.getBloques().add(bloque(fran, 3, "WOD – Fran", TipoWod.FOR_TIME,
                "21-15-9 For Time:\n- Thrusters (♂ 43 kg / ♀ 29 kg)\n- Pull-ups\n\nScaled: Thrusters 30/20 kg + Ring Rows o Band Pull-ups\n\nTime Cap: 10 minutos\n\nBenchmark: Sub 5 min = Elite | Sub 8 min = Bueno",
                "Mantener Thrusters unbroken en el set de 21 si es posible. Pull-ups: estrategia 15+6, 9+6, 9. El mayor WOD de hombros del año."));
        wodRepository.save(fran);

        // ── Día -3: Murph (FOR_TIME) ──────────────────────────────────────────
        Wod murph = Wod.builder()
                .nombre("Murph").diaSemana(ds(hoy.minusDays(3))).fecha(hoy.minusDays(3)).tipo(TipoWod.FOR_TIME).build();
        murph.getBloques().add(bloque(murph, 1, "Warm Up", TipoWod.OTRO,
                "15 minutos de movilidad:\n- 2 min foam roll espalda\n- 2 min foam roll piernas\n- Inchworms 2x10\n- World's Greatest Stretch 5 c/lado\n- Arm swings 20 rep\n- 400m trote tranquilo",
                "Murph es un WOD de resistencia. El calentamiento NO debe agotar. Hidratarse bien antes de empezar."));
        murph.getBloques().add(bloque(murph, 2, "WOD – Murph", TipoWod.FOR_TIME,
                "For Time (con chaleco 9/6 kg para Rx+):\n1. 1 milla (1.600m) de carrera\n2. 100 Pull-ups\n3. 200 Push-ups\n4. 300 Air Squats\n5. 1 milla (1.600m) de carrera\n\nPartición: 20 rondas de 5 PU + 10 PU + 15 AS\n\nScaled: 800m, Band Pull-ups, Knee Push-ups\nTime Cap: 60 minutos",
                "El mayor WOD del año. Estrategia: usar partición Cindy entre las dos millas. No salir rápido en la primera milla. Cuidar las manos."));
        wodRepository.save(murph);

        // ── Día -2: Annie (FOR_TIME) ──────────────────────────────────────────
        Wod annie = Wod.builder()
                .nombre("Annie").diaSemana(ds(hoy.minusDays(2))).fecha(hoy.minusDays(2)).tipo(TipoWod.FOR_TIME).build();
        annie.getBloques().add(bloque(annie, 1, "Warm Up", TipoWod.OTRO,
                "3 rondas:\n- 1 minuto Jump Rope\n- 10 Inchworms\n- 10 World's Greatest Stretch (5 c/lado)\n- 15 Sit-ups\n\nDuración: 12 minutos",
                "Annie tiene Double-Unders. Practicar el timing de salto antes de arrancar. Si no tenés DU, usar Single-Unders x2."));
        annie.getBloques().add(bloque(annie, 2, "Skill – Double-Unders", TipoWod.OTRO,
                "Práctica de Double-Unders – 15 minutos:\n1. 3x1 min DU sin parar (descanso 30 seg)\n2. 3x30 reps DU con corte\n3. 2x50 reps DU sin corte (opcional)\n\nScaled: Practicar timing, usar Single-Unders en el WOD",
                "Para quien tiene DU inconsistentes: mejor SU x2 en Annie que frustrarse con errores. Calidad de movimiento primero."));
        annie.getBloques().add(bloque(annie, 3, "WOD – Annie", TipoWod.FOR_TIME,
                "50-40-30-20-10 For Time:\n- Double-Unders\n- Sit-ups (AbMat)\n\nScaled: Single-Unders x2 (100-80-60-40-20)\n\nTime Cap: 12 minutos\nBenchmark: Sub 8 min = Excelente",
                "Ir rápido en los sets grandes de DU mientras se pueda. Sit-ups son de baja demanda técnica, mantenerlos fluidos y sin parar."));
        wodRepository.save(annie);

        // ── Día -1: Olympic Lifting + Elizabeth (FOR_TIME) ───────────────────
        Wod elizabeth = Wod.builder()
                .nombre("Elizabeth").diaSemana(ds(hoy.minusDays(1))).fecha(hoy.minusDays(1)).tipo(TipoWod.FOR_TIME).build();
        elizabeth.getBloques().add(bloque(elizabeth, 1, "Movilidad Olímpica", TipoWod.OTRO,
                "15 minutos para Olympic Lifting:\n- Hip flexor stretch (lunge) 2 min c/lado\n- Ankle circles y dorsiflexión\n- Thoracic spine foam roll\n- 3x5 Romanian Deadlift con barra vacía\n- 3x3 Hang Muscle Clean con barra vacía",
                "La sesión de fuerza requiere cadera, tobillo y espalda torácica libre. No apurar este bloque."));
        elizabeth.getBloques().add(bloque(elizabeth, 2, "Fuerza – Clean & Jerk", TipoWod.OTRO,
                "Clean & Jerk en ascenso:\n5 series x 3 repeticiones\n60% → 65% → 70% → 75% → 80% del 1RM\n\nDescanso: 2 minutos entre series\nFoco: técnica del Jerk Split, recepción estable.",
                "Si no tienen 1RM establecido, empezar con peso técnico y subir según sensaciones. Día técnico, no de PR."));
        elizabeth.getBloques().add(bloque(elizabeth, 3, "WOD – Elizabeth", TipoWod.FOR_TIME,
                "21-15-9 For Time:\n- Cleans (♂ 61 kg / ♀ 43 kg)\n- Ring Dips\n\nScaled: Cleans 40/30 kg + Bar Dips o Box Dips\n\nTime Cap: 10 minutos\nBenchmark: Sub 7 min = Excelente",
                "Después de la sesión de Olympic lifting las piernas estarán cargadas. Bajar el peso si es necesario. Ring Dips exigen hombros frescos."));
        elizabeth.getBloques().add(bloque(elizabeth, 4, "Yoga Flow", TipoWod.OTRO,
                "Recuperación – 10 minutos:\n- Downward Dog: 1 min\n- Pigeon Pose: 2 min c/lado\n- Seated forward fold: 2 min\n- Supine twist: 1 min c/lado",
                null));
        wodRepository.save(elizabeth);

        // ── HOY: Grace (FOR_TIME) ─────────────────────────────────────────────
        Wod grace = Wod.builder()
                .nombre("Grace").diaSemana(ds(hoy)).fecha(hoy).tipo(TipoWod.FOR_TIME).build();
        grace.getBloques().add(bloque(grace, 1, "Warm Up – Progresión Clean & Jerk", TipoWod.OTRO,
                "2 rondas con barra vacía:\n- 5 Deadlift\n- 3 Hang Power Clean\n- 2 Power Clean\n- 1 Clean & Jerk\n\nLuego: progresión de carga hasta el peso de trabajo\nDuración: 10 minutos",
                "Grace es un sprint puro. Asegurarse de tener el jerk consolidado antes de arrancar. No llegar al peso de trabajo sin calentamiento previo."));
        grace.getBloques().add(bloque(grace, 2, "WOD – Grace", TipoWod.FOR_TIME,
                "30 Clean & Jerks For Time\n♂ 61 kg / ♀ 43 kg\n\nScaled: 40 / 30 kg\n\nBenchmark:\n⚡ Sub 3 min = Elite\n✓ Sub 5 min = Excelente\n○ Sub 7 min = Bueno\n\nSin Time Cap — test de velocidad puro.",
                "Estrategia según nivel:\n• Elite: Unbroken o sets de 15+15.\n• Intermedio: Sets de 5-10 con descansos mínimos.\n• Principiante: Sets de 3-5 con técnica sólida.\n\nPermitido: Power Clean + Push Jerk (más rápido que Squat Clean)."));
        wodRepository.save(grace);

        // ── MAÑANA: Helen (FOR_TIME) ──────────────────────────────────────────
        Wod helen = Wod.builder()
                .nombre("Helen").diaSemana(ds(hoy.plusDays(1))).fecha(hoy.plusDays(1)).tipo(TipoWod.FOR_TIME).build();
        helen.getBloques().add(bloque(helen, 1, "Warm Up", TipoWod.OTRO,
                "400m trote tranquilo + movilidad dinámica:\n- Leg swings frontales y laterales (10 c/lado)\n- Hip circles (10 c/lado)\n- Arm circles (10 adelante, 10 atrás)\n- 10 Good Mornings con barra vacía\n- 10 KB Swings con peso ligero\n\nDuración: 10 minutos",
                "Helen combina carrera, KB Swings y Pull-ups. Activar cadena posterior y grip antes de empezar."));
        helen.getBloques().add(bloque(helen, 2, "WOD – Helen", TipoWod.FOR_TIME,
                "3 Rounds For Time:\n- 400m Run\n- 21 Kettlebell Swings (♂ 24 kg / ♀ 16 kg)\n- 12 Pull-ups\n\nScaled: 400m Run + 21 KB 16/12 kg + 12 Ring Rows\n\nTime Cap: 20 minutos\nBenchmark: Sub 12 min = Excelente",
                "Estrategia: correr a ritmo sostenido, no sprint. KB Swings unbroken si es posible. Pull-ups: 8+4 o 6+6 para no llegar al fallo."));
        helen.getBloques().add(bloque(helen, 3, "Cool Down", TipoWod.OTRO,
                "Estiramiento y recuperación post WOD – 10 minutos:\n- Foam roll pantorrillas y cuádriceps: 2 min c/lado\n- Hip flexor stretch en lunge: 2 min c/lado\n- Lat stretch contra la pared: 2 min c/lado\n- Respiración diafragmática: 2 min",
                null));
        wodRepository.save(helen);

        // ── Completados ───────────────────────────────────────────────────────

        // Día -5: Cindy (AMRAP — sin duración, se registran rondas en nota)
        List.of(
            comp(lucas,     cindy, hoy.minusDays(5).atTime(9, 0),  Escala.RX,     "20 rondas completas!", null, EstadoEjecucion.COMPLETADO),
            comp(diego,     cindy, hoy.minusDays(5).atTime(9, 5),  Escala.RX,     "18 rondas.", null, EstadoEjecucion.COMPLETADO),
            comp(maria,     cindy, hoy.minusDays(5).atTime(9, 10), Escala.RX,     "16 rondas.", null, EstadoEjecucion.COMPLETADO),
            comp(ana,       cindy, hoy.minusDays(5).atTime(9, 15), Escala.SCALED, "Buena sesión, 14 rondas. Primeras semanas.", null, EstadoEjecucion.COMPLETADO),
            comp(sofia,     cindy, hoy.minusDays(5).atTime(9, 20), Escala.SCALED, "13 rondas.", null, EstadoEjecucion.COMPLETADO),
            comp(valentina, cindy, hoy.minusDays(5).atTime(9, 25), Escala.SCALED, "12 rondas.", null, EstadoEjecucion.COMPLETADO),
            comp(bruno,     cindy, hoy.minusDays(5).atTime(10, 0), Escala.ROOKIE, "Empezando CrossFit! 11 rondas.", null, EstadoEjecucion.COMPLETADO)
        ).forEach(wodCompletadoRepository::save);

        // Día -4: Fran (FOR_TIME)
        List.of(
            comp(lucas,     fran, hoy.minusDays(4).atTime(9, 0),  Escala.RX,     "3:30. Unbroken todo!", 210, EstadoEjecucion.COMPLETADO),
            comp(diego,     fran, hoy.minusDays(4).atTime(9, 5),  Escala.RX,     "4:02. Sets de 11+10 en thrusters.", 242, EstadoEjecucion.COMPLETADO),
            comp(mateo,     fran, hoy.minusDays(4).atTime(9, 10), Escala.RX,     "5:36.", 336, EstadoEjecucion.COMPLETADO),
            comp(ana,       fran, hoy.minusDays(4).atTime(9, 15), Escala.RX,     "Fran en 6:32, nuevo PR!", 392, EstadoEjecucion.COMPLETADO),
            comp(maria,     fran, hoy.minusDays(4).atTime(9, 20), Escala.RX,     "7:51. Sets de 7-7-7.", 471, EstadoEjecucion.COMPLETADO),
            comp(camila,    fran, hoy.minusDays(4).atTime(9, 25), Escala.SCALED, "5:45 Scaled.", 345, EstadoEjecucion.COMPLETADO),
            comp(valentina, fran, hoy.minusDays(4).atTime(9, 30), Escala.SCALED, "7:00 Scaled, muy bien!", 420, EstadoEjecucion.COMPLETADO),
            comp(bruno,     fran, hoy.minusDays(4).atTime(10, 0), Escala.ROOKIE, "8:54 Rookie.", 534, EstadoEjecucion.COMPLETADO)
        ).forEach(wodCompletadoRepository::save);

        // Día -3: Murph (FOR_TIME)
        List.of(
            comp(lucas,    murph, hoy.minusDays(3).atTime(9, 0),  Escala.RX,     "41:00 con chaleco. Bestia.", 2460, EstadoEjecucion.COMPLETADO),
            comp(diego,    murph, hoy.minusDays(3).atTime(9, 5),  Escala.RX,     "44:00. Partición 5+10+15.", 2640, EstadoEjecucion.COMPLETADO),
            comp(maria,    murph, hoy.minusDays(3).atTime(9, 10), Escala.RX,     "51:00 RX. La sesión más dura del año.", 3060, EstadoEjecucion.COMPLETADO),
            comp(ana,      murph, hoy.minusDays(3).atTime(9, 15), Escala.SCALED, "Murph Scaled 45:00. Con todo!", 2700, EstadoEjecucion.COMPLETADO),
            comp(bruno,    murph, hoy.minusDays(3).atTime(9, 20), Escala.ROOKIE, "52:00 Rookie. Las manos.", 3120, EstadoEjecucion.COMPLETADO),
            comp(sofia,    murph, hoy.minusDays(3).atTime(9, 25), Escala.SCALED, "57:00 Scaled. Primera vez, épico!", 3420, EstadoEjecucion.COMPLETADO)
        ).forEach(wodCompletadoRepository::save);

        // Día -2: Annie (FOR_TIME)
        List.of(
            comp(lucas,     annie, hoy.minusDays(2).atTime(9, 0),  Escala.RX,     "6:02. DU unbroken en los 50!", 362, EstadoEjecucion.COMPLETADO),
            comp(diego,     annie, hoy.minusDays(2).atTime(9, 5),  Escala.RX,     "6:15.", 375, EstadoEjecucion.COMPLETADO),
            comp(ana,       annie, hoy.minusDays(2).atTime(9, 10), Escala.RX,     "7:00. Nuevo PR en Annie.", 420, EstadoEjecucion.COMPLETADO),
            comp(camila,    annie, hoy.minusDays(2).atTime(9, 15), Escala.RX,     "7:30.", 450, EstadoEjecucion.COMPLETADO),
            comp(mateo,     annie, hoy.minusDays(2).atTime(9, 20), Escala.RX,     "8:00.", 480, EstadoEjecucion.COMPLETADO),
            comp(maria,     annie, hoy.minusDays(2).atTime(9, 25), Escala.RX,     "8:30. DU inconsistentes hoy.", 510, EstadoEjecucion.COMPLETADO),
            comp(bruno,     annie, hoy.minusDays(2).atTime(10, 0), Escala.ROOKIE, "6:30 Rookie con Single-Unders x2.", 390, EstadoEjecucion.COMPLETADO)
        ).forEach(wodCompletadoRepository::save);

        // Día -1: Elizabeth (FOR_TIME)
        List.of(
            comp(diego,     elizabeth, hoy.minusDays(1).atTime(9, 0),  Escala.RX,     "3:15. Ring Dips unbroken!", 195, EstadoEjecucion.COMPLETADO),
            comp(lucas,     elizabeth, hoy.minusDays(1).atTime(9, 5),  Escala.RX,     "3:38. Piernas cargadas del Clean.", 218, EstadoEjecucion.COMPLETADO),
            comp(maria,     elizabeth, hoy.minusDays(1).atTime(9, 10), Escala.RX,     "5:24.", 324, EstadoEjecucion.COMPLETADO),
            comp(mateo,     elizabeth, hoy.minusDays(1).atTime(9, 15), Escala.RX,     "5:45.", 345, EstadoEjecucion.COMPLETADO),
            comp(sofia,     elizabeth, hoy.minusDays(1).atTime(9, 20), Escala.RX,     "6:12.", 372, EstadoEjecucion.COMPLETADO),
            comp(ana,       elizabeth, hoy.minusDays(1).atTime(9, 25), Escala.RX,     "Elizabeth RX, 7:45!", 465, EstadoEjecucion.COMPLETADO),
            comp(bruno,     elizabeth, hoy.minusDays(1).atTime(10, 0), Escala.ROOKIE, "8:00 Rookie.", 480, EstadoEjecucion.COMPLETADO),
            comp(valentina, elizabeth, hoy.minusDays(1).atTime(10, 5), Escala.SCALED, "8:33 Scaled. Box dips.", 513, EstadoEjecucion.COMPLETADO)
        ).forEach(wodCompletadoRepository::save);

        // HOY: Grace (FOR_TIME) — todos los atletas participan
        List.of(
            comp(lucas,     grace, hoy.atTime(9, 5),  Escala.RX,     "Nuevo PR! Sets de 10-10-5-5.", 175, EstadoEjecucion.COMPLETADO),
            comp(mateo,     grace, hoy.atTime(9, 7),  Escala.RX,     "Sets de 10-10-10.", 195, EstadoEjecucion.COMPLETADO),
            comp(diego,     grace, hoy.atTime(9, 6),  Escala.RX,     "Técnica sólida, ritmo constante.", 210, EstadoEjecucion.COMPLETADO),
            comp(maria,     grace, hoy.atTime(9, 10), Escala.RX,     "Sets de 6-5-5-5-4-5.", 245, EstadoEjecucion.COMPLETADO),
            comp(camila,    grace, hoy.atTime(9, 8),  Escala.RX,     null, 250, EstadoEjecucion.COMPLETADO),
            comp(ana,       grace, hoy.atTime(9, 10), Escala.RX,     "Grace en 4:20!", 260, EstadoEjecucion.COMPLETADO),
            comp(sofia,     grace, hoy.atTime(9, 12), Escala.RX,     "Sets de 5 todo el tiempo.", 285, EstadoEjecucion.COMPLETADO),
            comp(valentina, grace, hoy.atTime(9, 9),  Escala.SCALED, "Scaled 40 kg, técnica perfecta.", 220, EstadoEjecucion.COMPLETADO),
            comp(nicolas,   grace, hoy.atTime(9, 14), Escala.ROOKIE, null, 330, EstadoEjecucion.COMPLETADO),
            comp(bruno,     grace, hoy.atTime(9, 11), Escala.ROOKIE, "Sets de 3-3.", 315, EstadoEjecucion.COMPLETADO),
            comp(sebastian, grace, hoy.atTime(9, 15), Escala.ROOKIE, "Primer Grace!", 350, EstadoEjecucion.COMPLETADO),
            comp(julia,     grace, hoy.atTime(9, 13), Escala.RX,     "Lesión de hombro, paré preventivamente.", 90, EstadoEjecucion.ABANDONADO)
        ).forEach(wodCompletadoRepository::save);
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private Usuario save(Usuario u) {
        return usuarioRepository.save(u);
    }

    private Usuario atleta(String nombre, String email, String password, Rol rol) {
        return Usuario.builder()
                .nombre(nombre).email(email)
                .passwordHash(encoder.encode(password))
                .rol(rol).build();
    }

    private BloqueWod bloque(Wod wod, int orden, String nombre, TipoWod tipo, String descripcion, String observaciones) {
        return BloqueWod.builder()
                .wod(wod).orden(orden).nombre(nombre).tipo(tipo)
                .descripcion(descripcion).observaciones(observaciones)
                .build();
    }

    private WodCompletado comp(Usuario u, Wod wod, LocalDateTime ts,
                               Escala escala, String nota,
                               Integer durSeg, EstadoEjecucion estado) {
        return WodCompletado.builder()
                .usuario(u).wod(wod).completadoEn(ts)
                .escala(escala).nota(nota)
                .duracionSegundos(durSeg).estado(estado)
                .build();
    }

    private String ds(LocalDate fecha) {
        return switch (fecha.getDayOfWeek()) {
            case MONDAY    -> "Lunes";
            case TUESDAY   -> "Martes";
            case WEDNESDAY -> "Miércoles";
            case THURSDAY  -> "Jueves";
            case FRIDAY    -> "Viernes";
            case SATURDAY  -> "Sábado";
            case SUNDAY    -> "Domingo";
        };
    }
}
