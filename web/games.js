// ============================================================================
// Amor Diario Web — Section 2: Juegos, Arena 3D, Karaoke y Fitness
// Exact port of:
//  - CoupleGamesScreen.kt
//  - Couple3DGameSection.kt
//  - WeeklyGameLogic.kt
//  - WeeklyRhythmLogic.kt / WeeklyRhythmSection.kt
//  - KaraokeSection.kt
//  - FitnessActivitiesSection.kt
//  - LoveModels.kt (allQuestions, starterKaraokeSongs, fitnessChallenges)
// ============================================================================

const GAME3D_SCORES_KEY = "amor_diario_game3d_scores_v1";
const WEEKLY_TARGET_DEFAULT = 14;
const ALL_PLAYLIST_KEY = "__ALL__";

// ----------------------------------------------------------------------------
// Strings (ES / EN exact parity with res/values/strings.xml & values-en)
// ----------------------------------------------------------------------------
const GAMES_STRINGS = {
  es: {
    games_header_friends: "Juegos y Retos de Amistad",
    games_header_couple: "Juegos en Pareja",
    games_subtitle: "Arena 3D, karaoke con YouTube Music y Spotify, y retos físicos sincronizados",
    games_sound_enable: "Activar sonidos",
    games_sound_mute: "Silenciar",
    games_tab_games: "Juegos",
    games_tab_karaoke: "Karaoke",
    games_tab_fitness: "Fitness",
    game_tab_3d: "Arena 3D",
    game_tab_quiz: "Quiz",
    game_tab_wheel: "Ruleta",
    game_tab_tictactoe: "3 en Raya",
    game_tab_connect4: "Conecta 4",
    game_tab_rps: "Piedra/Papel/Tijera",
    game_tab_most_likely: "¿Quién es más?",
    game_tab_truth_dare: "Verdad o Reto",
    game_tab_kiss_battle: "Reto de Besos",
    game3d_title: "Arena 3D en Pareja ✨",
    game3d_subtitle: "Atrapa corazones y estrellas 3D antes de que termine la ronda · Gira la cámara deslizando",
    game3d_weekly_reset_hint: "Marcador semanal sincronizado · Reinicio lunes 12:00 AM",
    game3d_turn_label: "Turno: {0}",
    game3d_round_hud: "Ronda: {0} pts · {1}s · Combo x{2}",
    game3d_last_round_hud: "Última ronda: {0} pts",
    game3d_tap_to_start: "Toca para iniciar ronda de 25 s",
    game3d_restart_btn: "Reiniciar ronda",
    game3d_play_btn: "Jugar ronda 3D",
    game3d_pts_fmt: "{0} pts",
    game3d_legend: "❤️ +1 · ⭐ +3 · ⬛ -1",
    games_quiz_quick1: "Café juntos ☕",
    games_quiz_quick2: "Abrazo largo 🫂",
    games_quiz_quick3: "Peli y mantita 🎬",
    games_quiz_quick4: "Viaje sorpresa ✈️",
    games_quiz_affinity_title: "Nivel de Afinidad de Hoy",
    games_quiz_category_fmt: "Categoría: {0}",
    games_quiz_flip_hint: "Toca «Revelar 3D» abajo para voltear",
    games_quiz_no_answer: "Sin respuesta aún",
    games_quiz_revealed_title: "¡Respuestas Reveladas!",
    games_quiz_match_btn: "¡Coincidimos! (+10%)",
    games_quiz_answer_label_fmt: "Respuesta de {0}",
    games_quiz_show_question: "Ver Pregunta",
    games_quiz_reveal_3d: "Revelar 3D",
    games_quiz_save_memory: "Guardar Recuerdo",
    games_quiz_share_chat: "Enviar al Chat",
    games_quiz_next: "Siguiente",
    games_wheel_opt1: "☕ Cita de café o helado hoy",
    games_wheel_opt2: "🎬 Maratón de su película favorita",
    games_wheel_opt3: "📸 Recrear su foto más tierna",
    games_wheel_opt4: "💌 Carta escrita a mano o voz",
    games_wheel_opt5: "🍳 Cocinar algo delicioso juntos",
    games_wheel_opt6: "🌙 Paseo nocturno mirando estrellas",
    games_wheel_prompt: "Toca Girar para elegir su plan",
    games_wheel_spin_btn: "Girar Ruleta",
    games_ttt_turn_fmt: "Turno actual: {0}",
    games_ttt_draw: "¡Empate perfecto! 🤝",
    games_ttt_win_fmt: "¡Ganó {0}! 🏆",
    games_ttt_reset_btn: "Reiniciar Tablero",
    games_likely_1: "¿Quién es más probable que pida postre aunque esté lleno/a?",
    games_likely_2: "¿Quién tarda más eligiendo película?",
    games_likely_3: "¿Quién se duerme primero en videollamada?",
    games_likely_4: "¿Quién da los abrazos más largos sin soltar?",
    games_likely_5: "¿Quién planea el próximo viaje sorpresa?",
    games_likely_vote_fmt: "Votaron por: {0} ✨",
    games_likely_next_btn: "Siguiente Tarjeta",
    games_tod_truth1: "¿Cuál fue el momento exacto en que pensaste «qué increíble vínculo tenemos»?",
    games_tod_truth2: "¿Qué pequeño detalle diario mío te alegra más el día?",
    games_tod_truth3: "¿Qué aventura juntos te da más ilusión este año?",
    games_tod_dare1: "Manda un audio de 10 segundos contando por qué te encanta nuestra amistad/relación 🎙️",
    games_tod_dare2: "Dibuja en NoteIt algo tierno en 20 segundos y mándalo al chat 🎨",
    games_tod_dare3: "Envía un abrazo virtual seguido de 3 palabras bonitas 🫂",
    games_tod_truth_fmt: "VERDAD:\n{0}",
    games_tod_dare_fmt: "RETO:\n{0}",
    games_tod_prompt: "Elige Verdad o Reto para jugar",
    games_tod_truth_btn: "Verdad",
    games_tod_dare_btn: "Reto",
    games_kiss_title: "¡Toca rápido para ganar el abrazo!",
    games_kiss_subtitle: "Duelo en vivo por turnos o juntos en la misma pantalla",
    games_kiss_reset_btn: "Reiniciar Duelo",
    weekly_goal_card_title: "Reto semanal combinado",
    weekly_goal_breakdown_fmt: "Preguntas: {0} · Dinámicas y juegos: {1}",
    weekly_goal_progress_fmt: "{0} / {1}",
    weekly_goal_completed_badge: "¡Objetivo semanal cumplido! ✨",
    weekly_goal_contribs_fmt: "{0}: {1} · {2}: {3}",
    weekly_goal_recap_btn: "Resumen",
    weekly_goal_capsule_btn_desc: "Abrir cápsulas del tiempo",
    weekly_recap_title: "Resumen semanal de momentos",
    weekly_recap_subtitle_fmt: "Esta semana · {1}/7 días activos",
    turn_link_required: "🔒 Vincula a tu pareja para jugar en tiempo real",
    turn_waiting_partner_fmt: "Turno de tu pareja ({0}) · Esperando…",
    game3d_turn_mine_label: "Tu turno: {0}",
    games_quiz_your_turn: "Tu turno · Escribe tu respuesta",
    games_quiz_send_turn_btn: "Enviar mi respuesta y pasar turno",
    games_quiz_partner_ready_fmt: "✅ {0} ya respondió (oculta hasta revelar)",
    games_quiz_both_ready: "✨ ¡Ambos respondieron! Ya pueden revelar 3D",
    weekly_recap_streak_fmt: "Racha compartida: {0} días",
    weekly_recap_stat_questions: "Preguntas",
    weekly_recap_stat_wildcards_fmt: "Comodines: {0}",
    weekly_recap_stat_games: "Juegos y dinámicas",
    weekly_recap_stat_3d_fmt: "3D semanal: {0} pts",
    weekly_recap_stat_memories: "Momentos y cartas",
    weekly_recap_stat_sleep: "Noches de sueño",
    weekly_recap_stat_capsules_fmt: "Cápsulas: {0} abiertas · {1} selladas",
    weekly_recap_stat_moods_fmt: "Moods y notas compartidas esta semana: {0}",
    weekly_recap_highlights_title: "Lo más destacado",
    weekly_recap_highlights_empty: "Aún no hay momentos esta semana. ¡Respondan la pregunta diaria o jueguen juntos!",
    weekly_recap_open_capsules: "⏳ Cápsula del tiempo",
    weekly_recap_close: "Cerrar",
    hub_filter_all: "Todas",
    karaoke_default_artist: "Favorita",
    karaoke_default_playlist: "Nuestras",
    karaoke_default_lyric_line: "♪ Canta conmigo ♪",
    karaoke_mic_perm_needed: "Activa el permiso de micrófono para grabar tu voz.",
    karaoke_title: "Karaoke en Pareja 🎤",
    karaoke_subtitle: "Catálogo de 10 canciones, pistas y apertura en YouTube Music o Spotify",
    karaoke_add_song_btn: "Añadir",
    karaoke_pause_btn: "Pausar",
    karaoke_sing_btn: "Cantar Letra",
    karaoke_min_1s_msg: "Graba al menos 1 segundo de canto.",
    karaoke_send_voice_btn: "Enviar Voz",
    karaoke_record_duet_btn: "Grabar Dueto",
    karaoke_invite_btn: "Invitar",
    karaoke_playlist_count_fmt: "Playlist en Pareja ({0} canciones)",
    karaoke_open_ytm_desc: "Abrir en YouTube Music",
    karaoke_delete_song_desc: "Eliminar canción",
    karaoke_dialog_default_lyrics: "♪ Esta canción siempre nos conecta ♪\n♪ Cántala conmigo hoy ♪",
    karaoke_add_dialog_title: "Añadir Canción al Karaoke 🎶",
    karaoke_add_song_name_label: "Nombre de la canción",
    karaoke_add_artist_label: "Artista",
    karaoke_add_playlist_label: "Playlist (ej. Románticas, Viaje)",
    karaoke_add_ytm_label: "Enlace YouTube Music (opcional)",
    karaoke_add_spotify_label: "Enlace Spotify (opcional)",
    karaoke_add_lyrics_label: "Letra por líneas (una por renglón)",
    karaoke_add_lyrics_placeholder: "Línea 1\nLínea 2\nLínea 3",
    karaoke_recording_fmt: "Grabando... {0}s",
    karaoke_ai_omitted_note: "Letra con Varka AI no disponible en web (requiere clave/App Check en servidor).",
    fitness_title: "Actividad Física en Pareja 💪",
    fitness_subtitle_fmt: "Rutinas sincronizadas juntos o por llamada · {0} completadas",
    fitness_btn_challenge: "Reto",
    fitness_duration_kcal_fmt: "{0} min · ~{1} kcal",
    fitness_btn_pause: "Pausar",
    fitness_btn_start: "Iniciar Rutina",
    fitness_btn_done: "¡Logrado!",
    fitness_auto_complete_fmt: "¡Completaron {0} min juntos (~{1} kcal)! 💪💖",
    fitness_manual_complete_fmt: "Rutina en pareja completada: {0} min (~{1} kcal) 💪",
    fitness_new_dialog_title: "Nuevo Reto Físico en Pareja 💪",
    fitness_new_name_label: "Actividad (ej. Salto de cuerda)",
    fitness_new_minutes_label: "Minutos",
    fitness_new_desc_label: "Descripción rápida",
    fitness_new_default_desc: "Meta física personalizada en pareja",
    fitness_new_use_btn: "Usar Reto",
    common_save: "Guardar",
    common_cancel: "Cancelar"
  },
  en: {
    games_header_friends: "Friendship Games & Challenges",
    games_header_couple: "Couple Games",
    games_subtitle: "3D Arena, karaoke with YouTube Music & Spotify, and synced fitness challenges",
    games_sound_enable: "Enable sounds",
    games_sound_mute: "Mute",
    games_tab_games: "Games",
    games_tab_karaoke: "Karaoke",
    games_tab_fitness: "Fitness",
    game_tab_3d: "3D Arena",
    game_tab_quiz: "Quiz",
    game_tab_wheel: "Wheel",
    game_tab_tictactoe: "Tic-Tac-Toe",
    game_tab_connect4: "Connect 4",
    game_tab_rps: "Rock/Paper/Scissors",
    game_tab_most_likely: "Most Likely",
    game_tab_truth_dare: "Truth or Dare",
    game_tab_kiss_battle: "Kiss Battle",
    game3d_title: "Couple 3D Arena ✨",
    game3d_subtitle: "Catch 3D hearts & stars before the round ends · Drag to rotate camera",
    game3d_weekly_reset_hint: "Synced weekly scoreboard · Resets Monday 12:00 AM",
    game3d_turn_label: "Turn: {0}",
    game3d_round_hud: "Round: {0} pts · {1}s · Combo x{2}",
    game3d_last_round_hud: "Last round: {0} pts",
    game3d_tap_to_start: "Tap to start a 25 s round",
    game3d_restart_btn: "Restart round",
    game3d_play_btn: "Play 3D round",
    game3d_pts_fmt: "{0} pts",
    game3d_legend: "❤️ +1 · ⭐ +3 · ⬛ -1",
    games_quiz_quick1: "Coffee together ☕",
    games_quiz_quick2: "Long hug 🫂",
    games_quiz_quick3: "Movie & blanket 🎬",
    games_quiz_quick4: "Surprise trip ✈️",
    games_quiz_affinity_title: "Today's Affinity Score",
    games_quiz_category_fmt: "Category: {0}",
    games_quiz_flip_hint: "Tap \"Reveal 3D\" below to flip",
    games_quiz_no_answer: "No answer yet",
    games_quiz_revealed_title: "Answers Revealed!",
    games_quiz_match_btn: "We matched! (+10%)",
    games_quiz_answer_label_fmt: "{0}'s answer",
    games_quiz_show_question: "View Question",
    games_quiz_reveal_3d: "Reveal 3D",
    games_quiz_save_memory: "Save Memory",
    games_quiz_share_chat: "Share to Chat",
    games_quiz_next: "Next",
    games_wheel_opt1: "☕ Coffee or ice cream date today",
    games_wheel_opt2: "🎬 Marathon of your favorite movie",
    games_wheel_opt3: "📸 Recreate your cutest photo",
    games_wheel_opt4: "💌 Handwritten or voice letter",
    games_wheel_opt5: "🍳 Cook something yummy together",
    games_wheel_opt6: "🌙 Evening walk stargazing",
    games_wheel_prompt: "Tap Spin to pick your plan",
    games_wheel_spin_btn: "Spin Wheel",
    games_ttt_turn_fmt: "Current turn: {0}",
    games_ttt_draw: "Perfect tie! 🤝",
    games_ttt_win_fmt: "{0} won! 🏆",
    games_ttt_reset_btn: "Reset Board",
    games_likely_1: "Who is most likely to order dessert even when full?",
    games_likely_2: "Who takes longer picking a movie?",
    games_likely_3: "Who falls asleep first on video call?",
    games_likely_4: "Who gives the longest hugs without letting go?",
    games_likely_5: "Who plans the next surprise trip?",
    games_likely_vote_fmt: "Voted for: {0} ✨",
    games_likely_next_btn: "Next Card",
    games_tod_truth1: "What exact moment made you think \"what an amazing bond we have\"?",
    games_tod_truth2: "What tiny daily detail of mine brightens your day the most?",
    games_tod_truth3: "What adventure together excites you the most this year?",
    games_tod_dare1: "Send a 10-second audio saying why you love our bond 🎙️",
    games_tod_dare2: "Draw something cute in NoteIt in 20 seconds and send it to chat 🎨",
    games_tod_dare3: "Send a virtual hug followed by 3 sweet words 🫂",
    games_tod_truth_fmt: "TRUTH:\n{0}",
    games_tod_dare_fmt: "DARE:\n{0}",
    games_tod_prompt: "Pick Truth or Dare to play",
    games_tod_truth_btn: "Truth",
    games_tod_dare_btn: "Dare",
    games_kiss_title: "Tap fast to win the hug!",
    games_kiss_subtitle: "Live duel in turns or together on one screen",
    games_kiss_reset_btn: "Reset Duel",
    weekly_goal_card_title: "Combined weekly challenge",
    weekly_goal_breakdown_fmt: "Questions: {0} · Games & dynamics: {1}",
    weekly_goal_progress_fmt: "{0} / {1}",
    weekly_goal_completed_badge: "Weekly goal completed! ✨",
    weekly_goal_contribs_fmt: "{0}: {1} · {2}: {3}",
    weekly_goal_recap_btn: "Recap",
    weekly_goal_capsule_btn_desc: "Open time capsules",
    weekly_recap_title: "Weekly moments recap",
    weekly_recap_subtitle_fmt: "This week · {1}/7 active days",
    turn_link_required: "🔒 Link your partner to play in real time",
    turn_waiting_partner_fmt: "Partner's turn ({0}) · Waiting…",
    game3d_turn_mine_label: "Your turn: {0}",
    games_quiz_your_turn: "Your turn · Write your answer",
    games_quiz_send_turn_btn: "Send my answer & pass turn",
    games_quiz_partner_ready_fmt: "✅ {0} answered (hidden until reveal)",
    games_quiz_both_ready: "✨ Both answered! Ready to reveal 3D",
    weekly_recap_streak_fmt: "Shared streak: {0} days",
    weekly_recap_stat_questions: "Questions",
    weekly_recap_stat_wildcards_fmt: "Wildcards: {0}",
    weekly_recap_stat_games: "Games & dynamics",
    weekly_recap_stat_3d_fmt: "Weekly 3D: {0} pts",
    weekly_recap_stat_memories: "Moments & letters",
    weekly_recap_stat_sleep: "Sleep nights",
    weekly_recap_stat_capsules_fmt: "Capsules: {0} opened · {1} sealed",
    weekly_recap_stat_moods_fmt: "Moods & notes shared this week: {0}",
    weekly_recap_highlights_title: "Top highlights",
    weekly_recap_highlights_empty: "No highlights this week yet. Answer today's question or play together!",
    weekly_recap_open_capsules: "⏳ Time capsule",
    weekly_recap_close: "Close",
    hub_filter_all: "All",
    karaoke_default_artist: "Favorite",
    karaoke_default_playlist: "Ours",
    karaoke_default_lyric_line: "♪ Sing with me ♪",
    karaoke_mic_perm_needed: "Enable microphone permission to record your voice.",
    karaoke_title: "Couple Karaoke 🎤",
    karaoke_subtitle: "10-song catalog, lyrics, and quick launch in YouTube Music or Spotify",
    karaoke_add_song_btn: "Add",
    karaoke_pause_btn: "Pause",
    karaoke_sing_btn: "Sing Lyrics",
    karaoke_min_1s_msg: "Record at least 1 second of singing.",
    karaoke_send_voice_btn: "Send Voice",
    karaoke_record_duet_btn: "Record Duet",
    karaoke_invite_btn: "Invite",
    karaoke_playlist_count_fmt: "Couple Playlist ({0} songs)",
    karaoke_open_ytm_desc: "Open in YouTube Music",
    karaoke_delete_song_desc: "Delete song",
    karaoke_dialog_default_lyrics: "♪ This song always connects us ♪\n♪ Sing it with me today ♪",
    karaoke_add_dialog_title: "Add Song to Karaoke 🎶",
    karaoke_add_song_name_label: "Song title",
    karaoke_add_artist_label: "Artist",
    karaoke_add_playlist_label: "Playlist (e.g. Romantic, Roadtrip)",
    karaoke_add_ytm_label: "YouTube Music link (optional)",
    karaoke_add_spotify_label: "Spotify link (optional)",
    karaoke_add_lyrics_label: "Lyrics by line (one per line)",
    karaoke_add_lyrics_placeholder: "Line 1\nLine 2\nLine 3",
    karaoke_recording_fmt: "Recording... {0}s",
    karaoke_ai_omitted_note: "Varka AI lyrics are not available on web (requires backend/App Check).",
    fitness_title: "Couple Fitness 💪",
    fitness_subtitle_fmt: "Synced workouts together or on call · {0} completed",
    fitness_btn_challenge: "Challenge",
    fitness_duration_kcal_fmt: "{0} min · ~{1} kcal",
    fitness_btn_pause: "Pause",
    fitness_btn_start: "Start Routine",
    fitness_btn_done: "Done!",
    fitness_auto_complete_fmt: "Completed {0} min together (~{1} kcal)! 💪💖",
    fitness_manual_complete_fmt: "Couple workout completed: {0} min (~{1} kcal) 💪",
    fitness_new_dialog_title: "New Couple Fitness Challenge 💪",
    fitness_new_name_label: "Activity (e.g. Jump rope)",
    fitness_new_minutes_label: "Minutes",
    fitness_new_desc_label: "Quick description",
    fitness_new_default_desc: "Custom couple fitness goal",
    fitness_new_use_btn: "Use Challenge",
    common_save: "Save",
    common_cancel: "Cancel"
  }
};

function gt(lang, key, ...args) {
  const dict = lang === "en" ? GAMES_STRINGS.en : GAMES_STRINGS.es;
  let s = dict[key] ?? GAMES_STRINGS.es[key] ?? key;
  args.forEach((arg, idx) => {
    s = s.replace(`{${idx}}`, String(arg ?? ""));
  });
  return s;
}

// ----------------------------------------------------------------------------
// Exact Android Catalogs (LoveModels.kt)
// ----------------------------------------------------------------------------
export const ALL_QUESTIONS = [
  { id: "q1", category: "Conexión", text: "¿Cuál fue el primer detalle mío que te hizo sonreír o enamorarte?" },
  { id: "q2", category: "Distancia", text: "¿Qué es lo primerito que quieres hacer cuando nos veamos frente a frente?" },
  { id: "q3", category: "Futuro", text: "Si pudiéramos viajar mañana a cualquier lugar del mundo juntos, ¿a dónde iríamos?" },
  { id: "q4", category: "Recuerdos", text: "¿Cuál ha sido nuestra conversación o llamada más inolvidable?" },
  { id: "q5", category: "Complicidad", text: "¿Qué canción te recuerda inmediatamente a nosotros?" },
  { id: "q6", category: "Ternura", text: "¿Qué pequeño gesto mío te hace sentir más amado/a incluso a través del teléfono?" },
  { id: "q7", category: "Diversión", text: "Si nuestra relación fuera una película, ¿qué título tendría?" },
  { id: "q8", category: "Sinceridad", text: "¿Qué meta o sueño te emociona más cumplir juntos este año?" },
  { id: "q9", category: "Hogar", text: "¿Qué rincón o ritual cotidiano juntos extrañas o disfrutas más?" },
  { id: "q10", category: "Inspiración", text: "¿Qué cualidad mía admiras en silencio y quieres recordarme hoy?" }
];

export const STARTER_KARAOKE_SONGS = [
  {
    id: "k1",
    title: "Contigo Bajo la Misma Luna",
    artist: "Dueto Romántico",
    playlist: "Románticas",
    lyrics: [
      "🎤 [Tú]: Miro al cielo y sé que tú también estás mirando...",
      "💞 [Tu Pareja]: Cada kilómetro se borra cuando escucho tu voz...",
      "✨ [Juntos]: ¡No hay distancia que apague nuestro corazón!",
      "🎶 [Tú]: Guardo cada abrazo para el día de nuestro encuentro...",
      "💖 [Juntos]: ¡Contigo siempre, bajo la misma luna!"
    ],
    emoji: "🌙",
    youtubeUrl: "https://music.youtube.com/search?q=baladas+romanticas+en+espanol+dueto",
    spotifyUrl: "https://open.spotify.com/search/baladas%20romanticas%20dueto"
  },
  {
    id: "k2",
    title: "Café de la Mañana Juntos",
    artist: "Playlist Acústica",
    playlist: "Para Despertar",
    lyrics: [
      "☀️ [Tú]: Buenos días, mi vida, ¿cómo amaneciste hoy?",
      "☕ [Tu Pareja]: Pensando en tu sonrisa desde que salió el sol...",
      "✨ [Juntos]: ¡Un café virtual y mil besos por videollamada!",
      "🎸 [Tú]: Qué suerte la mía de despertar eligiéndote otra vez."
    ],
    emoji: "☕",
    youtubeUrl: "https://music.youtube.com/search?q=musica+acustica+romantica+buenos+dias",
    spotifyUrl: "https://open.spotify.com/search/acustica%20romantica%20buenos%20dias"
  },
  {
    id: "k3",
    title: "Baila Conmigo en Llamada",
    artist: "Ritmo en Pareja",
    playlist: "Fiesta y Baile",
    lyrics: [
      "💃 [Tú]: Sube el volumen, hoy bailamos aunque estemos lejos...",
      "🕺 [Tu Pareja]: Dos pasos a la izquierda y una vuelta con sonrisa...",
      "🎶 [Juntos]: ¡Nuestro salón es la pista más bonita del mundo!"
    ],
    emoji: "💃",
    youtubeUrl: "https://music.youtube.com/search?q=pop+latino+alegre+para+bailar+en+pareja",
    spotifyUrl: "https://open.spotify.com/search/pop%20latino%20bailar%20pareja"
  },
  {
    id: "k4",
    title: "Kilómetros de Ternura",
    artist: "Sesión Lo-Fi",
    playlist: "Noche de Lluvia",
    lyrics: [
      "🌧️ [Tú]: Afuera llueve suave y escucho tu respiración...",
      "🎧 [Tu Pareja]: Pon play a la canción que guardamos para hoy...",
      "💙 [Juntos]: Cierro los ojos y te siento cerquita del corazón."
    ],
    emoji: "🌧️",
    youtubeUrl: "https://music.youtube.com/search?q=pop+suave+romantico+noche+de+lluvia",
    spotifyUrl: "https://open.spotify.com/search/pop%20suave%20noche%20de%20lluvia"
  },
  {
    id: "k5",
    title: "Nuestra Canción de Viaje",
    artist: "Indie Roadtrip",
    playlist: "Aventura",
    lyrics: [
      "🚗 [Tú]: Ventanas abajo, el mapa abierto y tu mano aquí...",
      "🌅 [Tu Pareja]: Cualquier destino vale si lo cantamos juntos...",
      "✨ [Juntos]: ¡Suban el coro que esta historia apenas comienza!"
    ],
    emoji: "🚗",
    youtubeUrl: "https://music.youtube.com/search?q=indie+pop+romantico+en+espanol+viaje",
    spotifyUrl: "https://open.spotify.com/search/indie%20pop%20romantico%20viaje"
  },
  {
    id: "k6",
    title: "Estrellas en la Ventana",
    artist: "Bolero Moderno",
    playlist: "Románticas",
    lyrics: [
      "✨ [Tú]: Conté mil estrellas esperando escuchar tu voz...",
      "🌹 [Tu Pareja]: Cada latido me recuerda por qué te elegí...",
      "💞 [Juntos]: Que nunca falte música en nuestra sala privada."
    ],
    emoji: "🌟",
    youtubeUrl: "https://music.youtube.com/search?q=boleros+modernos+romanticos",
    spotifyUrl: "https://open.spotify.com/search/boleros%20modernos%20romanticos"
  },
  {
    id: "k7",
    title: "Risas de Medianoche",
    artist: "Pop Nostálgico",
    playlist: "Clásicos Retro",
    lyrics: [
      "🕹️ [Tú]: Son las doce y seguimos riendo sin querer colgar...",
      "🌙 [Tu Pareja]: Que el reloj avance, contigo el tiempo se detiene...",
      "💫 [Juntos]: ¡Otro dueto más antes de irnos a dormir!"
    ],
    emoji: "🌃",
    youtubeUrl: "https://music.youtube.com/search?q=baladas+retro+espanol+para+cantar",
    spotifyUrl: "https://open.spotify.com/search/baladas%20retro%20espanol%20cantar"
  },
  {
    id: "k8",
    title: "Promesa de Domingo",
    artist: "Guitarra y Voz",
    playlist: "Para Despertar",
    lyrics: [
      "🎸 [Tú]: Domingo lento con olor a pan tostado y calma...",
      "💛 [Tu Pareja]: Me encanta compartir hasta los silencios contigo...",
      "☀️ [Juntos]: Qué bonito es construir hogar a tu lado."
    ],
    emoji: "🎸",
    youtubeUrl: "https://music.youtube.com/search?q=musica+romantica+guitarra+y+voz",
    spotifyUrl: "https://open.spotify.com/search/romantica%20guitarra%20y%20voz"
  },
  {
    id: "k9",
    title: "Fuego Lento y Sonrisas",
    artist: "R&B Latino",
    playlist: "Fiesta y Baile",
    lyrics: [
      "🔥 [Tú]: Con una mirada basta para encender la noche...",
      "🎶 [Tu Pareja]: Sigue este ritmo suave que escribí pensando en ti...",
      "💘 [Juntos]: ¡Bailamos juntos hasta que salga el sol!"
    ],
    emoji: "🔥",
    youtubeUrl: "https://music.youtube.com/search?q=r%26b+romantico+en+espanol",
    spotifyUrl: "https://open.spotify.com/search/r%26b%20romantico%20espanol"
  },
  {
    id: "k10",
    title: "Abrazo en Notas de Voz",
    artist: "Dúo de Corazón",
    playlist: "Románticas",
    lyrics: [
      "🎙️ [Tú]: Te dejo este verso guardado para cuando me extrañes...",
      "💌 [Tu Pareja]: Lo escucho cada noche antes de cerrar los ojos...",
      "🫂 [Juntos]: ¡Nunca estamos lejos si nos cantamos al oído!"
    ],
    emoji: "🎙️",
    youtubeUrl: "https://music.youtube.com/search?q=duetos+romanticos+espanol+karaoke",
    spotifyUrl: "https://open.spotify.com/search/duetos%20romanticos%20espanol"
  }
];

export const FITNESS_CHALLENGES = [
  {
    id: "f1",
    title: "Caminata Romántica Sincronizada",
    durationMinutes: 20,
    kcalEstimate: 110,
    description: "Salgan a caminar al mismo tiempo mientras hablan por llamada o comparten fotos de paisajes.",
    emoji: "🚶‍♀️"
  },
  {
    id: "f2",
    title: "Estiramiento y Yoga en Pareja",
    durationMinutes: 12,
    kcalEstimate: 45,
    description: "Respiren juntos y estiren cuello, espalda y hombros antes de dormir.",
    emoji: "🧘"
  },
  {
    id: "f3",
    title: "Reto Cardio: Baile Libre",
    durationMinutes: 15,
    kcalEstimate: 135,
    description: "Pongan su playlist favorita de karaoke y bailen sin parar durante 3 canciones.",
    emoji: "💃"
  },
  {
    id: "f4",
    title: "Circuito Fuerza en Pareja",
    durationMinutes: 10,
    kcalEstimate: 95,
    description: "3 rondas: 15 sentadillas, 10 flexiones suaves y 30 seg de plancha motivándose juntos.",
    emoji: "💪"
  },
  {
    id: "f5",
    title: "Trote Suave al Atardecer",
    durationMinutes: 25,
    kcalEstimate: 210,
    description: "Corran o troten a su ritmo y al terminar envíen una selfie sudando al chat.",
    emoji: "🏃"
  }
];

// ----------------------------------------------------------------------------
// WeeklyGameLogic.kt (ISO Monday Week Key & Scoreboard)
// ----------------------------------------------------------------------------
export function currentWeekKey(nowMillis = Date.now()) {
  const d = new Date(nowMillis);
  const target = new Date(d.getFullYear(), d.getMonth(), d.getDate());
  // ISO-8601: Monday = 1 ... Sunday = 7, minimalDaysInFirstWeek = 4
  const dayNr = (target.getDay() + 6) % 7;
  target.setDate(target.getDate() - dayNr + 3);
  const weekYear = target.getFullYear();
  const jan4 = new Date(weekYear, 0, 4);
  const jan4DayNr = (jan4.getDay() + 6) % 7;
  const firstThursday = new Date(weekYear, 0, 4 - jan4DayNr + 3);
  const weekNum = 1 + Math.round((target.getTime() - firstThursday.getTime()) / (7 * 86400000));
  return `${weekYear}-W${String(weekNum).padStart(2, "0")}`;
}

export function categoryForWeek(weekKey = currentWeekKey()) {
  return `game3d_week_${weekKey}`;
}

export function memoryDocIdFor3D(weekKey, uid) {
  const cleanWeek = String(weekKey || "").replace(/[^a-zA-Z0-9_-]/g, "_").slice(0, 24);
  const cleanUid = String(uid || "").replace(/[^a-zA-Z0-9_-]/g, "_").slice(0, 60);
  return `game3d_${cleanWeek}_${cleanUid}`;
}

export function isWeekly3DScoreMemory(memory) {
  return memory?.memoryType === "quiz" && typeof memory?.category === "string" && memory.category.startsWith("game3d_week_");
}

export function loadLocalWeekly3DScores(weekKey = currentWeekKey()) {
  try {
    const raw = localStorage.getItem(GAME3D_SCORES_KEY);
    if (!raw) return { weekKey, myScore: 0, partnerScore: 0 };
    const parsed = JSON.parse(raw);
    if (parsed?.weekKey !== weekKey) {
      return { weekKey, myScore: 0, partnerScore: 0 };
    }
    return {
      weekKey,
      myScore: Math.max(0, Number(parsed.myScore) || 0),
      partnerScore: Math.max(0, Number(parsed.partnerScore) || 0)
    };
  } catch {
    return { weekKey, myScore: 0, partnerScore: 0 };
  }
}

export function saveLocalWeekly3DScores(weekKey, myScore, partnerScore) {
  const payload = {
    weekKey,
    myScore: Math.max(0, Math.floor(myScore || 0)),
    partnerScore: Math.max(0, Math.floor(partnerScore || 0))
  };
  try {
    localStorage.setItem(GAME3D_SCORES_KEY, JSON.stringify(payload));
  } catch {
    // ignore storage errors
  }
  return payload;
}

export function addLocalWeekly3DScore(weekKey, forMe, delta, floorMinScore = 0) {
  const current = loadLocalWeekly3DScores(weekKey);
  if (forMe) {
    const nextMine = Math.max(current.myScore, floorMinScore) + Math.max(0, Math.floor(delta || 0));
    return saveLocalWeekly3DScores(weekKey, nextMine, current.partnerScore);
  }
  const nextPartner = Math.max(current.partnerScore, floorMinScore) + Math.max(0, Math.floor(delta || 0));
  return saveLocalWeekly3DScores(weekKey, current.myScore, nextPartner);
}

export function extractWeeklyScoreboard(memories, myUid, partnerUid, weekKey, localScores) {
  const cat = categoryForWeek(weekKey);
  const weekDocs = (memories || []).filter((m) => m.memoryType === "quiz" && m.category === cat);
  let remoteMy = 0;
  let remotePartner = 0;

  for (const m of weekDocs) {
    const parsed = parseInt(String(m.title || "").trim(), 10);
    const val = Number.isFinite(parsed) && parsed > 0 ? parsed : 0;
    if (m.authorUid === myUid) remoteMy = Math.max(remoteMy, val);
    else if (partnerUid ? m.authorUid === partnerUid : m.authorUid !== myUid) {
      remotePartner = Math.max(remotePartner, val);
    }
  }

  const sameWeekLocal = localScores && localScores.weekKey === weekKey;
  const localMy = sameWeekLocal ? Math.max(0, localScores.myScore || 0) : 0;
  const localPartner = sameWeekLocal ? Math.max(0, localScores.partnerScore || 0) : 0;
  return {
    weekKey,
    myScore: Math.max(remoteMy, localMy),
    partnerScore: Math.max(remotePartner, localPartner)
  };
}

// ----------------------------------------------------------------------------
// WeeklyRhythmLogic.kt (Weekly Goal Summary + Recap)
// ----------------------------------------------------------------------------
function dayKeyFromMs(ms) {
  const d = new Date(ms);
  const pad = (n) => String(n).padStart(2, "0");
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
}

function weekRangeMsMonday(nowMs) {
  const d = new Date(nowMs);
  const dayNr = (d.getDay() + 6) % 7; // Monday = 0
  const start = new Date(d.getFullYear(), d.getMonth(), d.getDate() - dayNr, 0, 0, 0, 0).getTime();
  return { start, end: start + 7 * 86400000 };
}

export function computeWeeklyMomentsRecap({
  memories = [],
  blindAnswers = [],
  chatMessages = [],
  sleepLogs = [],
  members = [],
  myUid = "",
  partnerUid = "",
  sharedStreakDays = 0,
  localWeeklyScores = null,
  nowMs = Date.now(),
  weeklyTarget = WEEKLY_TARGET_DEFAULT
}) {
  const weekKey = currentWeekKey(nowMs);
  const { start, end } = weekRangeMsMonday(nowMs);
  const inWeek = (ts) => ts >= start && ts < end;
  const isMe = (uid) => Boolean(uid) && uid === myUid;

  const activeDays = new Set();
  const highlights = [];

  let questionsAnsweredCount = 0;
  let wildcardAnsweredCount = 0;
  let myQuestions = 0;
  let partnerQuestions = 0;

  for (const ans of blindAnswers) {
    const ts = ans.createdAtMs || ans.updatedAtMs || 0;
    if (!inWeek(ts)) continue;
    questionsAnsweredCount++;
    if (String(ans.questionId || "").startsWith("wq")) wildcardAnsweredCount++;
    if (isMe(ans.authorUid)) myQuestions++;
    else partnerQuestions++;
    activeDays.add(ans.dayKey || dayKeyFromMs(ts));
  }

  let gamesAndDynamicsCount = 0;
  let memoriesAndLettersCount = 0;
  let unlockedCapsulesCount = 0;
  let pendingTimedCapsulesCount = 0;
  let myDynamics = 0;
  let partnerDynamics = 0;
  let moodsSharedCount = 0;

  const isGift = (m) => m.memoryType === "capsule" && typeof m.category === "string" && m.category.startsWith("xmas_gift|");

  for (const m of memories) {
    if (m.id === "xmas_tree_cfg" || m.category === "xmas_tree_config" || m.category === "user_theme_config") continue;
    const ts = m.createdAtMs || m.eventTimestamp || m.updatedAtMs || 0;

    if (m.memoryType === "capsule" && !isGift(m)) {
      if ((m.openedAtMillis || 0) > 0 || (m.eventTimestamp || 0) <= nowMs) unlockedCapsulesCount++;
      else pendingTimedCapsulesCount++;
    }

    if (!inWeek(ts)) continue;
    activeDays.add(dayKeyFromMs(ts));

    if (m.category === "thinking_now" || m.memoryType === "mood_log") {
      moodsSharedCount++;
      continue;
    }

    if (["quiz", "karaoke", "fitness", "home_date"].includes(m.memoryType)) {
      if (!isWeekly3DScoreMemory(m) && !(typeof m.category === "string" && m.category.startsWith("turngame_"))) {
        gamesAndDynamicsCount++;
        if (isMe(m.authorUid)) myDynamics++;
        else partnerDynamics++;
        if (highlights.length < 6) {
          highlights.push({ emoji: m.emoji || "🎲", title: m.title || m.memoryType });
        }
      }
    } else if (!isGift(m)) {
      memoriesAndLettersCount++;
      if (highlights.length < 6 && m.title) {
        highlights.push({ emoji: m.emoji || "💌", title: m.title });
      }
    }
  }

  for (const mb of members) {
    if (inWeek(mb.updatedAtMs || 0)) moodsSharedCount++;
  }

  const sleepNightsCount = sleepLogs.filter((s) => inWeek(s.createdAtMs || s.wakeTimeMs || 0)).length;

  for (const msg of chatMessages) {
    const ts = msg.createdAtMs || 0;
    if (!inWeek(ts)) continue;
    if (msg.msgType === "quiz" || msg.msgType === "karaoke" || msg.msgType === "hug") {
      activeDays.add(dayKeyFromMs(ts));
    }
  }

  const scoreboard = extractWeeklyScoreboard(memories, myUid, partnerUid, weekKey, localWeeklyScores);
  const game3dScoreCombined = scoreboard.myScore + scoreboard.partnerScore;
  // Give credit for active 3D rounds if score > 0
  if (scoreboard.myScore > 0) myDynamics += 1;
  if (scoreboard.partnerScore > 0) partnerDynamics += 1;

  const totalGamesPoints = gamesAndDynamicsCount + (game3dScoreCombined > 0 ? Math.min(4, Math.ceil(game3dScoreCombined / 15)) : 0);
  const totalProgress = Math.min(weeklyTarget, questionsAnsweredCount + totalGamesPoints);

  return {
    weekKey,
    activeDaysCount: Math.min(7, activeDays.size),
    sharedStreakDays,
    questionsAnsweredCount,
    wildcardAnsweredCount,
    gamesAndDynamicsCount: totalGamesPoints,
    game3dScoreCombined,
    memoriesAndLettersCount,
    sleepNightsCount,
    unlockedCapsulesCount,
    pendingTimedCapsulesCount,
    moodsSharedCount,
    highlights,
    weeklyGoal: {
      weekKey,
      weeklyTarget,
      questionsPoints: questionsAnsweredCount,
      gamesAndDynamicsPoints: totalGamesPoints,
      totalProgress,
      progressFraction: Math.min(1, totalProgress / Math.max(1, weeklyTarget)),
      isCompleted: totalProgress >= weeklyTarget,
      myContributions: myQuestions + myDynamics,
      partnerContributions: partnerQuestions + partnerDynamics
    }
  };
}

// ----------------------------------------------------------------------------
// Internal Runtime Handles (for proper animationFrame & interval cleanup)
// ----------------------------------------------------------------------------
const runtime = {
  arenaRafId: null,
  arenaTimerId: null,
  arenaKey: "",
  arenaState: null,
  karaokeIntervalId: null,
  karaokeRecTimerId: null,
  fitnessIntervalId: null
};

export function stopGamesRuntime() {
  if (runtime.arenaRafId !== null) {
    cancelAnimationFrame(runtime.arenaRafId);
    runtime.arenaRafId = null;
  }
  if (runtime.arenaTimerId !== null) {
    clearInterval(runtime.arenaTimerId);
    runtime.arenaTimerId = null;
  }
  if (runtime.karaokeIntervalId !== null) {
    clearInterval(runtime.karaokeIntervalId);
    runtime.karaokeIntervalId = null;
  }
  if (runtime.karaokeRecTimerId !== null) {
    clearInterval(runtime.karaokeRecTimerId);
    runtime.karaokeRecTimerId = null;
  }
  if (runtime.fitnessIntervalId !== null) {
    clearInterval(runtime.fitnessIntervalId);
    runtime.fitnessIntervalId = null;
  }
}

export function createInitialGamesState() {
  return {
    hubTab: 0, // 0=Juegos, 1=Karaoke, 2=Fitness
    selectedGame: "GAME_3D", // GAME_3D, QUIZ, WHEEL, TIC_TAC_TOE, MOST_LIKELY, TRUTH_OR_DARE, KISS_BATTLE
    // Arena 3D
    playingForMe: true,
    lastRoundScore: 0,
    // Quiz 3D
    questionIndex: 0,
    quizFlipped: false,
    quizMyAnswer: "",
    quizPartnerAnswer: "",
    quizAffinity: 65,
    quizConfetti: false,
    // Wheel
    wheelResult: "",
    wheelSpinCount: 0,
    // TicTacToe & Turn-based Synced Games
    tttBoard: ["", "", "", "", "", "", "", "", ""],
    tttIsFirstTurn: true,
    tttLocalMode: null,
    tttLocalState: null,
    c4LocalMode: null,
    c4LocalState: null,
    rpsLocalMode: null,
    rpsLocalState: null,
    rpsLocalTurnUid: "",
    turnBlockedMsg: "",
    // Most Likely
    likelyIndex: 0,
    likelyVote: null,
    // Truth or Dare
    todResult: "",
    // Kiss Battle
    kissMy: 0,
    kissPartner: 0,
    // Karaoke
    karaokePlaylist: ALL_PLAYLIST_KEY,
    karaokeActiveId: "k1",
    karaokeLineIndex: 0,
    karaokePlaying: false,
    karaokeRecording: false,
    karaokeRecSec: 0,
    karaokeMicNote: "",
    // Fitness
    fitnessActiveId: "f1",
    fitnessRunning: false,
    fitnessTotalSec: 20 * 60,
    fitnessRemSec: 20 * 60
  };
}

// ----------------------------------------------------------------------------
// 3D Arena Engine (Couple3DGameSection.kt HTML5 Canvas Port)
// ----------------------------------------------------------------------------
function getArenaThemeColors(themePreset) {
  const styles = getComputedStyle(document.documentElement);
  const readVar = (name, fallback) => styles.getPropertyValue(name).trim() || fallback;
  const isPipboy = themePreset === "pipboy_retro";
  const isPokedex = themePreset === "pokedex_trainer";
  const isDark = document.documentElement.dataset.themeDark === "true";

  if (isPipboy) {
    return {
      bgTop: "#050E05",
      bgBottom: "#091809",
      ring: "rgba(74, 246, 38, 0.34)",
      heart: "#4AF626",
      star: "#B7FF6B",
      shadow: "#1E4D1B",
      text: "#C8FFBE",
      spark: "#B7FF6B"
    };
  }
  if (isPokedex) {
    return {
      bgTop: "#14080B",
      bgBottom: "#230E14",
      ring: "rgba(255, 59, 78, 0.35)",
      heart: "#FF3B4E",
      star: "#FFD447",
      shadow: "#00E5FF",
      text: "#FFF3F5",
      spark: "#FFD447"
    };
  }
  return {
    bgTop: isDark ? "#0D0B18" : "#25142E",
    bgBottom: isDark ? "#1C1333" : "#401E4E",
    ring: isDark ? "rgba(255, 255, 255, 0.16)" : "rgba(255, 224, 240, 0.25)",
    heart: readVar("--primary", "#FF5C8A"),
    star: "#FFD447",
    shadow: "#4F5D75",
    text: "#FFFFFF",
    spark: "#FFE082"
  };
}

function hexToRgb(hex) {
  const clean = String(hex || "").replace("#", "").trim();
  if (clean.length === 3) {
    return {
      r: parseInt(clean[0] + clean[0], 16) || 255,
      g: parseInt(clean[1] + clean[1], 16) || 100,
      b: parseInt(clean[2] + clean[2], 16) || 140
    };
  }
  if (clean.length >= 6) {
    return {
      r: parseInt(clean.slice(0, 2), 16) || 255,
      g: parseInt(clean.slice(2, 4), 16) || 100,
      b: parseInt(clean.slice(4, 6), 16) || 140
    };
  }
  return { r: 255, g: 92, b: 138 };
}

function shadeColor(hex, factor) {
  const { r, g, b } = hexToRgb(hex);
  const clamp = (v) => Math.max(0, Math.min(255, Math.round(v)));
  return `rgb(${clamp(r * factor)}, ${clamp(g * factor)}, ${clamp(b * factor)})`;
}

function spawnOrb(id) {
  const r = Math.random();
  const kind = r < 0.2 ? "GOLD_STAR" : r < 0.36 ? "SHADOW_CUBE" : "HEART_CRYSTAL";
  return {
    id,
    x: (Math.random() - 0.5) * 2.2,
    y: (Math.random() - 0.5) * 1.4,
    z: 3.6 + Math.random() * 2.8,
    speed: 0.72 + Math.random() * 0.65,
    kind,
    spin: Math.random() * Math.PI * 2,
    hitScreenX: 0,
    hitScreenY: 0,
    hitRadius: 24
  };
}

function projectMeshPoint(vx, vy, vz, cx, cy, r, rotY, rotX) {
  const cosY = Math.cos(rotY);
  const sinY = Math.sin(rotY);
  const cosX = Math.cos(rotX);
  const sinX = Math.sin(rotX);
  const rx = vx * cosY - vz * sinY;
  const rz1 = vx * sinY + vz * cosY;
  const ry = vy * cosX - rz1 * sinX;
  const rz = vy * sinX + rz1 * cosX;
  const p = 1 / (1 + rz * 0.24);
  return { x: cx + rx * r * p, y: cy + ry * r * p, z: rz };
}

function drawHeart3D(ctx, cx, cy, r, angle, baseColor) {
  const rotX = Math.sin(angle * 0.6) * 0.28;
  const segments = 20;
  const frontRim = [];
  const backRim = [];
  for (let i = 0; i < segments; i++) {
    const t = (i / segments) * Math.PI * 2;
    const hx = (16 * Math.pow(Math.sin(t), 3)) / 16;
    const hy = -(13 * Math.cos(t) - 5 * Math.cos(2 * t) - 2 * Math.cos(3 * t) - Math.cos(4 * t)) / 16;
    frontRim.push(projectMeshPoint(hx * 1.05, hy * 1.05, 0.24, cx, cy, r, angle, rotX));
    backRim.push(projectMeshPoint(hx * 1.05, hy * 1.05, -0.24, cx, cy, r, angle, rotX));
  }
  const fCenter = projectMeshPoint(0, 0.05, 0.56, cx, cy, r, angle, rotX);
  const bCenter = projectMeshPoint(0, 0.05, -0.56, cx, cy, r, angle, rotX);
  const tris = [];
  for (let i = 0; i < segments; i++) {
    const ni = (i + 1) % segments;
    const sSide = 0.62 + 0.24 * Math.cos(angle + i * 0.35);
    tris.push({ pts: [frontRim[i], frontRim[ni], backRim[ni]], shade: sSide });
    tris.push({ pts: [frontRim[i], backRim[ni], backRim[i]], shade: sSide * 0.9 });
    tris.push({ pts: [fCenter, frontRim[i], frontRim[ni]], shade: 0.92 + 0.22 * Math.sin(angle + i * 0.3) });
    tris.push({ pts: [bCenter, backRim[ni], backRim[i]], shade: 0.56 + 0.18 * Math.sin(angle + i * 0.3 + 1.5) });
  }
  tris.sort((a, b) => (b.pts[0].z + b.pts[1].z + b.pts[2].z) - (a.pts[0].z + a.pts[1].z + a.pts[2].z));
  for (const t of tris) {
    ctx.beginPath();
    ctx.moveTo(t.pts[0].x, t.pts[0].y);
    ctx.lineTo(t.pts[1].x, t.pts[1].y);
    ctx.lineTo(t.pts[2].x, t.pts[2].y);
    ctx.closePath();
    ctx.fillStyle = shadeColor(baseColor, t.shade);
    ctx.fill();
  }
  const rim = Math.cos(angle) >= 0 ? frontRim : backRim;
  ctx.beginPath();
  ctx.moveTo(rim[0].x, rim[0].y);
  for (let i = 1; i < segments; i++) ctx.lineTo(rim[i].x, rim[i].y);
  ctx.closePath();
  ctx.strokeStyle = "rgba(255,255,255,0.52)";
  ctx.lineWidth = Math.max(1, r * 0.055);
  ctx.stroke();
  ctx.beginPath();
  ctx.arc(cx - r * 0.24, cy - r * 0.22, Math.max(2, r * 0.16), 0, Math.PI * 2);
  ctx.fillStyle = "rgba(255,255,255,0.52)";
  ctx.fill();
}

function drawStar3D(ctx, cx, cy, r, angle, baseColor) {
  const rotX = Math.sin(angle * 0.7) * 0.32;
  const ring = [];
  for (let i = 0; i < 10; i++) {
    const a = -Math.PI / 2 + i * (Math.PI / 5);
    const d = i % 2 === 0 ? 1.15 : 0.48;
    ring.push(projectMeshPoint(Math.cos(a) * d, Math.sin(a) * d, 0, cx, cy, r, angle, rotX));
  }
  const fApex = projectMeshPoint(0, 0, 0.5, cx, cy, r, angle, rotX);
  const bApex = projectMeshPoint(0, 0, -0.5, cx, cy, r, angle, rotX);
  const faces = [];
  for (let i = 0; i < 10; i++) {
    const ni = (i + 1) % 10;
    faces.push({ pts: [fApex, ring[i], ring[ni]], shade: i % 2 === 0 ? 1.18 : 0.88 });
    faces.push({ pts: [bApex, ring[ni], ring[i]], shade: i % 2 === 0 ? 0.72 : 0.52 });
  }
  faces.sort((a, b) => (b.pts[0].z + b.pts[1].z + b.pts[2].z) - (a.pts[0].z + a.pts[1].z + a.pts[2].z));
  for (const f of faces) {
    ctx.beginPath();
    ctx.moveTo(f.pts[0].x, f.pts[0].y);
    ctx.lineTo(f.pts[1].x, f.pts[1].y);
    ctx.lineTo(f.pts[2].x, f.pts[2].y);
    ctx.closePath();
    ctx.fillStyle = shadeColor(baseColor, f.shade);
    ctx.fill();
    ctx.strokeStyle = "rgba(255,255,255,0.38)";
    ctx.lineWidth = Math.max(0.7, r * 0.035);
    ctx.stroke();
  }
  ctx.beginPath();
  ctx.arc(fApex.x, fApex.y, Math.max(2, r * 0.14), 0, Math.PI * 2);
  ctx.fillStyle = "rgba(255,255,255,0.72)";
  ctx.fill();
}

function drawCube3D(ctx, cx, cy, r, angle, baseColor) {
  const s = 0.7;
  const rotX = angle * 0.55;
  const verts = [
    [-s, -s, -s], [s, -s, -s], [s, s, -s], [-s, s, -s],
    [-s, -s, s], [s, -s, s], [s, s, s], [-s, s, s]
  ].map(([vx, vy, vz]) => projectMeshPoint(vx, vy, vz, cx, cy, r, angle, rotX));
  const quads = [
    { idx: [0, 1, 2, 3], shade: 0.62 },
    { idx: [4, 5, 6, 7], shade: 1.05 },
    { idx: [0, 1, 5, 4], shade: 0.88 },
    { idx: [2, 3, 7, 6], shade: 0.55 },
    { idx: [1, 2, 6, 5], shade: 0.78 },
    { idx: [0, 3, 7, 4], shade: 0.70 }
  ];
  quads.sort((a, b) => {
    const za = a.idx.reduce((acc, k) => acc + verts[k].z, 0) / 4;
    const zb = b.idx.reduce((acc, k) => acc + verts[k].z, 0) / 4;
    return zb - za;
  });
  for (const q of quads) {
    ctx.beginPath();
    ctx.moveTo(verts[q.idx[0]].x, verts[q.idx[0]].y);
    for (let i = 1; i < 4; i++) ctx.lineTo(verts[q.idx[i]].x, verts[q.idx[i]].y);
    ctx.closePath();
    ctx.fillStyle = shadeColor(baseColor, q.shade);
    ctx.fill();
    ctx.strokeStyle = "rgba(255,255,255,0.36)";
    ctx.lineWidth = Math.max(0.9, r * 0.045);
    ctx.stroke();
  }
  const xr = r * 0.24;
  ctx.beginPath();
  ctx.moveTo(cx - xr, cy - xr);
  ctx.lineTo(cx + xr, cy + xr);
  ctx.moveTo(cx + xr, cy - xr);
  ctx.lineTo(cx - xr, cy + xr);
  ctx.strokeStyle = "rgba(255,255,255,0.82)";
  ctx.lineWidth = Math.max(1.5, r * 0.08);
  ctx.stroke();
}

function mountArena3D(canvas, hudEl, statusBtn, controls) {
  const {
    lang,
    gs,
    themePreset,
    getScoreboard,
    onAddPoints,
    playSound,
    triggerHeartPulse,
    isAnimationsEnabled,
    onRoundEnd,
    canPlay = () => true
  } = controls;

  if (runtime.arenaRafId !== null) cancelAnimationFrame(runtime.arenaRafId);
  if (runtime.arenaTimerId !== null) clearInterval(runtime.arenaTimerId);

  const st = {
    playing: false,
    timeLeft: 25,
    roundPts: 0,
    combo: 0,
    yaw: 0,
    pitch: 0,
    dragging: false,
    moved: false,
    lastX: 0,
    lastY: 0,
    nextId: 1,
    orbs: Array.from({ length: 6 }, (_, i) => spawnOrb(i + 1)),
    sparks: [],
    lastTs: 0,
    palette: getArenaThemeColors(themePreset)
  };
  st.nextId = 7;
  runtime.arenaState = st;

  const updateHud = () => {
    if (!hudEl) return;
    if (st.playing) {
      hudEl.textContent = gt(lang, "game3d_round_hud", st.roundPts, st.timeLeft, st.combo);
    } else if (gs.lastRoundScore > 0) {
      hudEl.textContent = gt(lang, "game3d_last_round_hud", gs.lastRoundScore);
    } else {
      hudEl.textContent = gt(lang, "game3d_tap_to_start");
    }
    if (statusBtn) {
      statusBtn.textContent = st.playing ? gt(lang, "game3d_restart_btn") : gt(lang, "game3d_play_btn");
    }
  };

  const startRound = () => {
    if (!canPlay()) {
      playSound("ALERT");
      return;
    }
    st.playing = true;
    st.timeLeft = 25;
    st.roundPts = 0;
    st.combo = 0;
    st.orbs = Array.from({ length: 6 }, (_, i) => spawnOrb(i + 1));
    st.sparks = [];
    st.nextId = 7;
    playSound("HEARTBEAT");
    updateHud();

    if (runtime.arenaTimerId !== null) clearInterval(runtime.arenaTimerId);
    runtime.arenaTimerId = setInterval(() => {
      if (!st.playing) return;
      st.timeLeft -= 1;
      if (st.timeLeft <= 0) {
        st.timeLeft = 0;
        st.playing = false;
        gs.lastRoundScore = st.roundPts;
        clearInterval(runtime.arenaTimerId);
        runtime.arenaTimerId = null;
        if (st.roundPts > 0) {
          playSound("SUCCESS");
          triggerHeartPulse();
        }
        updateHud();
        if (typeof onRoundEnd === "function") onRoundEnd(st.roundPts);
      } else {
        updateHud();
      }
    }, 1000);
  };

  if (statusBtn) {
    statusBtn.onclick = () => startRound();
  }

  const hitTest = (clientX, clientY) => {
    const rect = canvas.getBoundingClientRect();
    const x = clientX - rect.left;
    const y = clientY - rect.top;

    if (!st.playing) {
      startRound();
      return;
    }
    if (!canPlay()) {
      playSound("ALERT");
      return;
    }

    // Check near-to-far so foreground orb wins
    const ordered = [...st.orbs].sort((a, b) => a.z - b.z);
    for (const orb of ordered) {
      const dx = x - orb.hitScreenX;
      const dy = y - orb.hitScreenY;
      const radius = Math.max(30, orb.hitRadius * 1.45);
      if (dx * dx + dy * dy <= radius * radius) {
        if (orb.kind === "SHADOW_CUBE") {
          st.combo = 0;
          st.roundPts = Math.max(0, st.roundPts - 1);
          playSound("ALERT");
        } else {
          st.combo += 1;
          const basePts = orb.kind === "GOLD_STAR" ? 3 : 1;
          const bonus = st.combo >= 4 ? 1 : 0;
          const earned = basePts + bonus;
          st.roundPts += earned;

          const sb = getScoreboard();
          onAddPoints(true, earned, sb.myScore);

          if (st.combo % 5 === 0) {
            playSound("SUCCESS");
            triggerHeartPulse();
          } else {
            playSound(orb.kind === "GOLD_STAR" ? "CHIP_SELECT" : "TAP");
          }
        }

        // Spawn 10 burst sparks
        if (isAnimationsEnabled()) {
          const sparkColor = orb.kind === "GOLD_STAR" ? st.palette.star : orb.kind === "SHADOW_CUBE" ? st.palette.shadow : st.palette.heart;
          for (let i = 0; i < 10; i++) {
            const ang = (Math.PI * 2 * i) / 10 + Math.random() * 0.25;
            const spd = 40 + Math.random() * 75;
            st.sparks.push({ x: orb.hitScreenX, y: orb.hitScreenY, vx: Math.cos(ang) * spd, vy: Math.sin(ang) * spd, life: 1, color: sparkColor });
          }
        }

        const replacement = spawnOrb(st.nextId++);
        Object.assign(orb, replacement);
        updateHud();
        return;
      }
    }
  };

  canvas.onpointerdown = (e) => {
    st.dragging = true;
    st.moved = false;
    st.lastX = e.clientX;
    st.lastY = e.clientY;
    try { canvas.setPointerCapture(e.pointerId); } catch { /* ignore */ }
  };

  canvas.onpointermove = (e) => {
    if (!st.dragging) return;
    const dx = e.clientX - st.lastX;
    const dy = e.clientY - st.lastY;
    if (Math.abs(dx) + Math.abs(dy) > 6) st.moved = true;
    st.lastX = e.clientX;
    st.lastY = e.clientY;
    st.yaw = Math.max(-0.6, Math.min(0.6, st.yaw + dx * 0.0042));
    st.pitch = Math.max(-0.45, Math.min(0.45, st.pitch + dy * 0.0042));
  };

  canvas.onpointerup = (e) => {
    if (st.dragging && !st.moved) {
      hitTest(e.clientX, e.clientY);
    }
    st.dragging = false;
  };
  canvas.onpointercancel = () => { st.dragging = false; };

  const tick = (ts) => {
    if (!document.body.contains(canvas)) {
      stopGamesRuntime();
      return;
    }
    const dt = st.lastTs ? Math.min(0.05, (ts - st.lastTs) / 1000) : 0.016;
    st.lastTs = ts;

    const dpr = Math.min(2, window.devicePixelRatio || 1);
    const width = Math.max(240, canvas.clientWidth || 320);
    const height = Math.max(220, canvas.clientHeight || 260);
    if (canvas.width !== Math.round(width * dpr) || canvas.height !== Math.round(height * dpr)) {
      canvas.width = Math.round(width * dpr);
      canvas.height = Math.round(height * dpr);
    }
    const ctx = canvas.getContext("2d");
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0);

    // Gentle camera relax
    if (!st.dragging) {
      st.yaw *= 0.94;
      st.pitch *= 0.94;
    }

    // Background gradient
    const grad = ctx.createLinearGradient(0, 0, 0, height);
    grad.addColorStop(0, st.palette.bgTop);
    grad.addColorStop(1, st.palette.bgBottom);
    ctx.fillStyle = grad;
    ctx.fillRect(0, 0, width, height);

    const cx = width / 2 + st.yaw * 78;
    const cy = height / 2 + st.pitch * 54;

    // 5 perspective tunnel rings
    for (let i = 1; i <= 5; i++) {
      const z = ((i * 1.15 - ((ts / 1000) * (st.playing ? 1.15 : 0.25)) % 1.15));
      const scale = 1 / Math.max(0.7, z * 0.48);
      const rx = width * 0.22 * scale;
      const ry = height * 0.20 * scale;
      ctx.beginPath();
      ctx.ellipse(cx, cy, rx, ry, 0, 0, Math.PI * 2);
      ctx.strokeStyle = st.palette.ring;
      ctx.lineWidth = Math.max(1, 2.2 - i * 0.25);
      ctx.stroke();
    }

    // Advance orbs
    const animOn = isAnimationsEnabled();
    for (const orb of st.orbs) {
      if (st.playing) {
        orb.z -= orb.speed * dt;
        orb.spin += dt * (orb.kind === "GOLD_STAR" ? 2.6 : 1.7);
      } else if (animOn) {
        orb.spin += dt * 0.9;
        orb.z -= dt * 0.22;
      }
      if (orb.z < 0.72) {
        Object.assign(orb, spawnOrb(st.nextId++));
      }
    }

    // Painter's algorithm far-to-near
    const sortedOrbs = [...st.orbs].sort((a, b) => b.z - a.z);
    for (const orb of sortedOrbs) {
      const projScale = 1.95 / Math.max(0.65, orb.z);
      const sx = cx + (orb.x - st.yaw * 0.85) * width * 0.26 * projScale;
      const sy = cy + (orb.y - st.pitch * 0.85) * height * 0.25 * projScale;
      const r = Math.max(10, Math.min(40, 15.5 * projScale));
      orb.hitScreenX = sx;
      orb.hitScreenY = sy;
      orb.hitRadius = r;

      const color = orb.kind === "GOLD_STAR"
        ? st.palette.star
        : orb.kind === "SHADOW_CUBE"
          ? st.palette.shadow
          : st.palette.heart;

      // Soft glow
      const glow = ctx.createRadialGradient(sx, sy, r * 0.2, sx, sy, r * 1.45);
      glow.addColorStop(0, shadeColor(color, 1.15).replace("rgb(", "rgba(").replace(")", ", 0.34)"));
      glow.addColorStop(1, "rgba(0,0,0,0)");
      ctx.fillStyle = glow;
      ctx.beginPath();
      ctx.arc(sx, sy, r * 1.45, 0, Math.PI * 2);
      ctx.fill();

      if (orb.kind === "GOLD_STAR") {
        drawStar3D(ctx, sx, sy, r, orb.spin, color);
      } else if (orb.kind === "SHADOW_CUBE") {
        drawCube3D(ctx, sx, sy, r, orb.spin, color);
      } else {
        drawHeart3D(ctx, sx, sy, r, orb.spin, color);
      }
    }

    // Burst sparks
    for (let i = st.sparks.length - 1; i >= 0; i--) {
      const sp = st.sparks[i];
      sp.x += sp.vx * dt;
      sp.y += sp.vy * dt;
      sp.life -= dt * 2.1;
      if (sp.life <= 0) {
        st.sparks.splice(i, 1);
        continue;
      }
      ctx.globalAlpha = Math.max(0, sp.life);
      ctx.fillStyle = sp.color;
      ctx.beginPath();
      ctx.arc(sp.x, sp.y, 3.2 * sp.life + 1, 0, Math.PI * 2);
      ctx.fill();
    }
    ctx.globalAlpha = 1;

    // Subtle idle overlay text
    if (!st.playing) {
      ctx.fillStyle = "rgba(0,0,0,0.28)";
      ctx.fillRect(0, height - 38, width, 38);
      ctx.fillStyle = st.palette.text;
      ctx.font = "700 13px sans-serif";
      ctx.textAlign = "center";
      ctx.textBaseline = "middle";
      ctx.fillText(gt(lang, "game3d_tap_to_start"), width / 2, height - 19);
    }

    runtime.arenaRafId = requestAnimationFrame(tick);
  };

  updateHud();
  runtime.arenaRafId = requestAnimationFrame(tick);
}

// ----------------------------------------------------------------------------
// Main View Renderer
// ----------------------------------------------------------------------------
export function renderGamesView(ctx) {
  const {
    el,
    lang,
    gs,
    isFriendsMode,
    myName,
    partnerName,
    myUid,
    partnerUid,
    memories,
    blindAnswers,
    chatMessages,
    sleepLogs,
    members,
    sharedStreakDays,
    localWeeklyScores,
    themePreset,
    soundEnabled,
    onToggleSound,
    onAddWeekly3DPoints,
    onShareQuizToChat,
    onSaveQuizToJar,
    onOpenRecap,
    onOpenCapsules,
    onAddKaraokeSong,
    onDeleteMemory,
    onSendVoiceKaraokeToChat,
    onInviteKaraokeChat,
    onCompleteWorkout,
    onCreateCustomWorkout,
    onOpenAddKaraokeModal,
    onOpenAddFitnessModal,
    voiceRecorder,
    playSound,
    triggerHeartPulse,
    isAnimationsEnabled,
    rerender
  } = ctx;

  // Clean up previous timers before re-rendering
  if (runtime.karaokeIntervalId !== null) {
    clearInterval(runtime.karaokeIntervalId);
    runtime.karaokeIntervalId = null;
  }
  if (runtime.fitnessIntervalId !== null) {
    clearInterval(runtime.fitnessIntervalId);
    runtime.fitnessIntervalId = null;
  }
  if (gs.hubTab !== 0 || gs.selectedGame !== "GAME_3D") {
    if (runtime.arenaRafId !== null) {
      cancelAnimationFrame(runtime.arenaRafId);
      runtime.arenaRafId = null;
    }
    if (runtime.arenaTimerId !== null) {
      clearInterval(runtime.arenaTimerId);
      runtime.arenaTimerId = null;
    }
  }

  const weekKey = currentWeekKey();
  const scoreboard = extractWeeklyScoreboard(memories, myUid, partnerUid, weekKey, localWeeklyScores);
  const recap = computeWeeklyMomentsRecap({
    memories,
    blindAnswers,
    chatMessages,
    sleepLogs: sleepLogs || [],
    members,
    myUid,
    partnerUid,
    sharedStreakDays,
    localWeeklyScores
  });

  // Header
  const header = el("div", { class: "games-header-row" }, [
    el("div", { class: "games-header-titles" }, [
      el("h2", {
        class: "games-title",
        text: gt(lang, isFriendsMode ? "games_header_friends" : "games_header_couple")
      }),
      el("p", { class: "games-sub", text: gt(lang, "games_subtitle") })
    ]),
    el("button", {
      type: "button",
      class: `chip games-sound-btn ${soundEnabled ? "active" : ""}`,
      title: gt(lang, soundEnabled ? "games_sound_mute" : "games_sound_enable"),
      text: `${soundEnabled ? "🔊" : "🔇"}`,
      onclick: () => {
        onToggleSound();
      }
    })
  ]);

  // 3 Top Hub Segmented Tabs
  const hubTabs = [
    { idx: 0, icon: "🎮", label: gt(lang, "games_tab_games") },
    { idx: 1, icon: "🎤", label: gt(lang, "games_tab_karaoke") },
    { idx: 2, icon: "💪", label: gt(lang, "games_tab_fitness") }
  ];
  const segmented = el("div", { class: "games-segmented", role: "tablist" }, hubTabs.map((tItem) =>
    el("button", {
      type: "button",
      role: "tab",
      "aria-selected": String(gs.hubTab === tItem.idx),
      class: `games-seg-btn ${gs.hubTab === tItem.idx ? "active" : ""}`,
      onclick: () => {
        if (gs.hubTab === tItem.idx) return;
        playSound("NAV_TAB");
        gs.hubTab = tItem.idx;
        if (tItem.idx !== 1) gs.karaokePlaying = false;
        if (tItem.idx !== 2) gs.fitnessRunning = false;
        rerender();
      }
    }, [
      el("span", { text: tItem.icon }),
      el("span", { text: tItem.label })
    ])
  ));

  const body = el("div", { class: "stack-md" });

  // =========================================================================
  // HUB TAB 0: JUEGOS
  // =========================================================================
  if (gs.hubTab === 0) {
    // WeeklyGoalBannerCard
    const g = recap.weeklyGoal;
    const goalCard = el("div", { class: `card weekly-goal-card ${g.isCompleted ? "is-done" : ""}` }, [
      el("div", { class: "weekly-goal-top" }, [
        el("div", { class: "weekly-goal-title-wrap" }, [
          el("span", { class: "weekly-goal-icon", text: g.isCompleted ? "✅" : "✨" }),
          el("div", {}, [
            el("div", { class: "weekly-goal-title", text: gt(lang, "weekly_goal_card_title") }),
            el("div", { class: "weekly-goal-sub", text: gt(lang, "weekly_goal_breakdown_fmt", g.questionsPoints, g.gamesAndDynamicsPoints) })
          ])
        ]),
        el("span", { class: "weekly-goal-pill", text: gt(lang, "weekly_goal_progress_fmt", g.totalProgress, g.weeklyTarget) })
      ]),
      el("div", { class: "progress-track" }, [
        el("div", { class: "progress-fill", style: { width: `${Math.round(g.progressFraction * 100)}%` } })
      ]),
      g.isCompleted
        ? el("div", { class: "weekly-goal-done-badge", text: gt(lang, "weekly_goal_completed_badge") })
        : null,
      el("div", { class: "weekly-goal-footer" }, [
        el("div", { class: "weekly-goal-meta" }, [
          el("div", { text: gt(lang, "weekly_goal_contribs_fmt", myName, g.myContributions, partnerName, g.partnerContributions) }),
          el("div", { class: "weekly-goal-week", text: gt(lang, "weekly_recap_subtitle_fmt", g.weekKey, recap.activeDaysCount) })
        ]),
        el("div", { class: "weekly-goal-actions" }, [
          el("button", {
            type: "button",
            class: "chat-icon-btn tonal",
            "aria-label": gt(lang, "weekly_goal_capsule_btn_desc"),
            title: gt(lang, "weekly_goal_capsule_btn_desc"),
            onclick: () => {
              playSound("CARD_OPEN");
              onOpenCapsules();
            }
          }, [el("span", { text: "⏳" })]),
          el("button", {
            type: "button",
            class: "btn btn-ghost btn-sm",
            text: gt(lang, "weekly_goal_recap_btn"),
            onclick: () => {
              playSound("CARD_OPEN");
              onOpenRecap(recap);
            }
          })
        ])
      ])
    ]);
    body.appendChild(goalCard);

    // Mini-Game Chips
    const gameTabs = [
      { id: "GAME_3D", emoji: "❤️", label: gt(lang, "game_tab_3d") },
      { id: "TIC_TAC_TOE", emoji: "⭕", label: gt(lang, "game_tab_tictactoe") },
      { id: "CONNECT_4", emoji: "🔴", label: gt(lang, "game_tab_connect4") },
      { id: "RPS", emoji: "✌️", label: gt(lang, "game_tab_rps") },
      { id: "QUIZ", emoji: "🎴", label: gt(lang, "game_tab_quiz") },
      { id: "WHEEL", emoji: "🎡", label: gt(lang, "game_tab_wheel") },
      { id: "MOST_LIKELY", emoji: "🤭", label: gt(lang, "game_tab_most_likely") },
      { id: "TRUTH_OR_DARE", emoji: "🔥", label: gt(lang, "game_tab_truth_dare") },
      { id: "KISS_BATTLE", emoji: "💋", label: gt(lang, "game_tab_kiss_battle") }
    ];
    const chipRow = el("div", { class: "games-chip-row" }, gameTabs.map((gtab) =>
      el("button", {
        type: "button",
        class: `chip games-mini-chip ${gs.selectedGame === gtab.id ? "active" : ""}`,
        onclick: () => {
          playSound("CHIP_SELECT");
          gs.selectedGame = gtab.id;
          rerender();
        }
      }, [
        el("span", { text: gtab.emoji }),
        el("span", { text: gtab.label })
      ])
    ));
    body.appendChild(chipRow);

    // Active Mini-Game
    if (gs.selectedGame === "GAME_3D") {
      const canSync3d = Boolean(myUid && partnerUid && ctx.onSaveTurnGame);
      const [roleA3d] = [myUid, partnerUid].sort();
      const memList3d = ctx.getMemories ? ctx.getMemories() : memories;
      const remoteArenaDoc = canSync3d ? (memList3d || []).find((m) => m.id === "turngame_arena3d") : null;
      let parsedArena = null;
      if (remoteArenaDoc?.body) {
        try { parsedArena = JSON.parse(remoteArenaDoc.body); } catch { parsedArena = null; }
      }
      if (parsedArena && (!gs.arena3dState || (parsedArena.updatedAtMs || 0) >= (gs.arena3dState.updatedAtMs || 0))) {
        gs.arena3dState = parsedArena;
      }
      const arenaState = gs.arena3dState || { round: 1, starterUid: roleA3d, turnUid: roleA3d, lastActorUid: "", lastRoundScore: 0, updatedAtMs: 0 };
      const activeArenaTurn = arenaState.currentTurnUid || arenaState.turnUid || roleA3d;
      const isMyArenaTurn = canSync3d && activeArenaTurn === myUid;

      const myPillPts = el("div", { class: "arena-score-pts", text: gt(lang, "game3d_pts_fmt", scoreboard.myScore) });
      const partnerPillPts = el("div", { class: "arena-score-pts", text: gt(lang, "game3d_pts_fmt", scoreboard.partnerScore) });

      const myPill = el("div", {
        class: `arena-score-pill ${isMyArenaTurn ? "active" : ""}`
      }, [
        el("div", { class: "arena-score-name", text: myName }),
        myPillPts
      ]);
      const partnerPill = el("div", {
        class: `arena-score-pill ${canSync3d && !isMyArenaTurn ? "active" : ""}`
      }, [
        el("div", { class: "arena-score-name", text: partnerName }),
        partnerPillPts
      ]);

      const canvas = el("canvas", { class: "arena-3d-canvas" });
      const hudEl = el("div", {
        class: "arena-hud-text",
        text: !canSync3d
          ? gt(lang, "turn_link_required")
          : !isMyArenaTurn
            ? gt(lang, "turn_waiting_partner_fmt", partnerName)
            : gt(lang, "game3d_tap_to_start")
      });
      const playBtn = el("button", {
        type: "button",
        class: "btn btn-primary",
        disabled: !isMyArenaTurn,
        text: gt(lang, "game3d_play_btn")
      });

      const arenaCard = el("div", { class: "card stack-sm" }, [
        el("div", { class: "games-card-head" }, [
          el("h3", { class: "games-card-title", text: gt(lang, "game3d_title") }),
          el("p", { class: "games-card-sub", text: gt(lang, "game3d_subtitle") }),
          el("div", { class: "arena-reset-hint", text: gt(lang, "game3d_weekly_reset_hint") })
        ]),
        el("div", { class: "arena-score-row" }, [myPill, partnerPill]),
        el("div", { class: "arena-turn-row" }, [
          el("span", {
            class: "arena-turn-badge",
            text: !canSync3d
              ? gt(lang, "turn_link_required")
              : isMyArenaTurn
                ? gt(lang, "game3d_turn_mine_label", myName)
                : gt(lang, "turn_waiting_partner_fmt", partnerName)
          }),
          el("span", { class: "arena-legend", text: gt(lang, "game3d_legend") })
        ]),
        el("div", { class: "arena-stage" }, [canvas]),
        el("div", { class: "arena-controls-row" }, [hudEl, playBtn])
      ]);
      body.appendChild(arenaCard);

      requestAnimationFrame(() => {
        if (!document.body.contains(canvas)) return;
        mountArena3D(canvas, hudEl, playBtn, {
          lang,
          gs,
          themePreset,
          getScoreboard: () => extractWeeklyScoreboard(ctx.getMemories ? ctx.getMemories() : memories, myUid, partnerUid, weekKey, ctx.getLocalWeeklyScores ? ctx.getLocalWeeklyScores() : localWeeklyScores),
          canPlay: () => isMyArenaTurn,
          onAddPoints: (_forMe, delta, currentDisplayed) => {
            if (!isMyArenaTurn) return;
            const next = onAddWeekly3DPoints(true, delta, currentDisplayed);
            if (next) {
              myPillPts.textContent = gt(lang, "game3d_pts_fmt", next.myScore);
              partnerPillPts.textContent = gt(lang, "game3d_pts_fmt", next.partnerScore);
            }
          },
          playSound,
          triggerHeartPulse,
          isAnimationsEnabled,
          onRoundEnd: (roundPts) => {
            if (!canSync3d || !isMyArenaTurn) return;
            const nextState = {
              round: (arenaState.round || 1) + 1,
              starterUid: arenaState.starterUid || roleA3d,
              turnUid: partnerUid,
              currentTurnUid: partnerUid,
              actorUid: myUid,
              lastActorUid: myUid,
              lastRoundScore: Math.max(0, Number(roundPts) || 0),
              updatedAtMs: Date.now()
            };
            gs.arena3dState = nextState;
            ctx.onSaveTurnGame("arena3d", `Arena 3D · R${nextState.round}`, JSON.stringify(nextState), "✨");
            rerender();
          }
        });
      });
    } else if (gs.selectedGame === "QUIZ") {
      const canSyncQuiz = Boolean(myUid && partnerUid && ctx.onSaveTurnGame);
      const [roleAQ, roleBQ] = [myUid, partnerUid].sort();
      const memListQ = ctx.getMemories ? ctx.getMemories() : memories;
      const remoteQuizDoc = canSyncQuiz ? (memListQ || []).find((m) => m.id === "turngame_quiz") : null;
      let parsedQuiz = null;
      if (remoteQuizDoc?.body) {
        try { parsedQuiz = JSON.parse(remoteQuizDoc.body); } catch { parsedQuiz = null; }
      }
      if (parsedQuiz && (!gs.quizSyncState || (parsedQuiz.updatedAtMs || 0) >= (gs.quizSyncState.updatedAtMs || 0))) {
        gs.quizSyncState = parsedQuiz;
      }
      const qst = gs.quizSyncState || {
        round: 1,
        questionIndex: gs.questionIndex || 0,
        answersByUid: {},
        starterUid: roleAQ,
        turnUid: roleAQ,
        currentTurnUid: roleAQ,
        revealed: false,
        affinityScore: gs.quizAffinity || 65,
        confetti: false,
        updatedAtMs: 0
      };
      const activeQIdx = Math.max(0, Number(qst.questionIndex) || 0) % ALL_QUESTIONS.length;
      const q = ALL_QUESTIONS[activeQIdx];
      const answers = qst.answersByUid || {};
      const mySavedAns = canSyncQuiz ? String(answers[myUid] || "") : String(gs.quizMyAnswer || "");
      const partnerSavedAns = canSyncQuiz ? String(answers[partnerUid] || "") : "";
      const mySubmitted = mySavedAns.trim().length > 0;
      const partnerSubmitted = partnerSavedAns.trim().length > 0;
      const bothSubmitted = mySubmitted && partnerSubmitted;
      const revealed = Boolean(qst.revealed);
      const activeTurnUid = qst.currentTurnUid || qst.turnUid || roleAQ;
      const isMyQuizTurn = canSyncQuiz && !revealed && !mySubmitted && activeTurnUid === myUid;

      const saveQuizState = (next) => {
        gs.quizSyncState = next;
        gs.questionIndex = next.questionIndex;
        gs.quizAffinity = next.affinityScore;
        gs.quizFlipped = Boolean(next.revealed);
        gs.quizConfetti = Boolean(next.confetti);
        if (canSyncQuiz) {
          ctx.onSaveTurnGame("quiz", `Duelo de Preguntas · R${next.round}`, JSON.stringify(next), "🎴");
        }
      };

      const quickOptions = [
        gt(lang, "games_quiz_quick1"),
        gt(lang, "games_quiz_quick2"),
        gt(lang, "games_quiz_quick3"),
        gt(lang, "games_quiz_quick4")
      ];
      const draftKey = `qdraft_${qst.round}_${activeQIdx}`;
      if (gs.quizDraftKey !== draftKey) {
        gs.quizDraftKey = draftKey;
        gs.quizMyAnswer = mySavedAns;
      }
      const myInput = el("input", {
        type: "text",
        class: "input",
        disabled: !isMyQuizTurn,
        value: isMyQuizTurn ? gs.quizMyAnswer : mySavedAns,
        placeholder: gt(lang, "games_quiz_answer_label_fmt", myName),
        oninput: (e) => { if (isMyQuizTurn) gs.quizMyAnswer = e.target.value; }
      });

      const statusBannerText = !canSyncQuiz
        ? gt(lang, "turn_link_required")
        : revealed
          ? gt(lang, "games_quiz_revealed_title")
          : bothSubmitted
            ? gt(lang, "games_quiz_both_ready")
            : isMyQuizTurn
              ? gt(lang, "games_quiz_your_turn")
              : gt(lang, "turn_waiting_partner_fmt", partnerName);

      const quizCard = el("div", { class: "card stack-md" }, [
        el("div", {
          class: `turn-status-pill ${isMyQuizTurn || bothSubmitted ? "is-my-turn" : "is-waiting"}`,
          role: "status",
          "aria-live": "polite",
          text: statusBannerText
        }),
        el("div", { class: "stack-sm" }, [
          el("div", { class: "row-between" }, [
            el("span", { class: "games-label-bold", text: gt(lang, "games_quiz_affinity_title") }),
            el("span", { class: "games-affinity-pct", text: `${qst.affinityScore || 65}%` })
          ]),
          el("div", { class: "progress-track" }, [
            el("div", { class: "progress-fill", style: { width: `${qst.affinityScore || 65}%` } })
          ])
        ]),
        el("div", { class: `quiz-flip-scene ${revealed ? "is-flipped" : ""}` }, [
          el("div", { class: "quiz-flip-inner" }, [
            el("div", { class: "quiz-face quiz-front" }, [
              el("div", { class: "games-chip-badge", text: gt(lang, "games_quiz_category_fmt", q.category) }),
              el("div", { class: "quiz-question-text", text: q.text }),
              el("div", { class: "quiz-hint", text: gt(lang, "games_quiz_flip_hint") })
            ]),
            el("div", { class: "quiz-face quiz-back" }, [
              el("div", { class: "games-card-title", text: gt(lang, "games_quiz_revealed_title") }),
              el("div", { class: "quiz-answer-box" }, [
                el("strong", { text: `${myName}: ` }),
                el("span", { text: mySavedAns.trim() || gt(lang, "games_quiz_no_answer") })
              ]),
              el("div", { class: "quiz-answer-box" }, [
                el("strong", { text: `${partnerName}: ` }),
                el("span", { text: partnerSavedAns.trim() || gt(lang, "games_quiz_no_answer") })
              ]),
              el("button", {
                type: "button",
                class: "btn btn-gold btn-sm",
                text: gt(lang, "games_quiz_match_btn"),
                onclick: () => {
                  saveQuizState({
                    ...qst,
                    affinityScore: Math.min(100, (qst.affinityScore || 65) + 7),
                    confetti: true,
                    actorUid: myUid,
                    lastActorUid: myUid,
                    updatedAtMs: Date.now()
                  });
                  playSound("SUCCESS");
                  triggerHeartPulse();
                  rerender();
                }
              })
            ])
          ])
        ]),
        qst.confetti ? el("div", { class: "quiz-confetti-row", text: "✨ 💖 🎉 💘 ✨" }) : null,
        el("div", { class: "games-quick-row" }, quickOptions.map((opt) =>
          el("button", {
            type: "button",
            class: "chip",
            disabled: !isMyQuizTurn,
            text: opt,
            onclick: () => {
              if (!isMyQuizTurn) return;
              playSound("CHIP_SELECT");
              gs.quizMyAnswer = opt;
              myInput.value = opt;
            }
          })
        )),
        el("div", { class: "field" }, [
          el("label", { text: gt(lang, "games_quiz_answer_label_fmt", myName) }),
          myInput
        ]),
        isMyQuizTurn
          ? el("button", {
              type: "button",
              class: "btn btn-primary",
              text: gt(lang, "games_quiz_send_turn_btn"),
              onclick: () => {
                const clean = String(gs.quizMyAnswer || "").trim();
                if (!clean) { playSound("ALERT"); return; }
                playSound("MSG_SENT");
                saveQuizState({
                  ...qst,
                  questionIndex: activeQIdx,
                  questionId: q.id || String(activeQIdx),
                  answersByUid: { ...answers, [myUid]: clean },
                  turnUid: partnerUid,
                  currentTurnUid: partnerUid,
                  actorUid: myUid,
                  lastActorUid: myUid,
                  updatedAtMs: Date.now()
                });
                rerender();
              }
            })
          : null,
        el("div", { class: "quiz-answer-box" }, [
          el("span", {
            text: !canSyncQuiz
              ? gt(lang, "turn_link_required")
              : revealed
                ? `${partnerName}: ${partnerSavedAns.trim() || gt(lang, "games_quiz_no_answer")}`
                : partnerSubmitted
                  ? gt(lang, "games_quiz_partner_ready_fmt", partnerName)
                  : gt(lang, "turn_waiting_partner_fmt", partnerName)
          })
        ]),
        el("div", { class: "games-btn-row" }, [
          el("button", {
            type: "button",
            class: "btn btn-primary",
            disabled: !canSyncQuiz || (!bothSubmitted && !revealed),
            text: gt(lang, revealed ? "games_quiz_show_question" : "games_quiz_reveal_3d"),
            onclick: () => {
              if (!canSyncQuiz || (!bothSubmitted && !revealed)) return;
              playSound("FLIP");
              saveQuizState({
                ...qst,
                revealed: !revealed,
                actorUid: myUid,
                lastActorUid: myUid,
                updatedAtMs: Date.now()
              });
              rerender();
            }
          }),
          el("button", {
            type: "button",
            class: "btn btn-ghost",
            disabled: !canSyncQuiz || (!revealed && !bothSubmitted && activeTurnUid !== myUid),
            text: `${gt(lang, "games_quiz_next")} →`,
            onclick: () => {
              playSound("CARD_OPEN");
              const nextStarter = qst.starterUid === roleAQ ? roleBQ : roleAQ;
              saveQuizState({
                round: (qst.round || 1) + 1,
                questionIndex: (activeQIdx + 1) % ALL_QUESTIONS.length,
                questionId: "",
                answersByUid: {},
                starterUid: nextStarter,
                turnUid: nextStarter,
                currentTurnUid: nextStarter,
                actorUid: myUid,
                lastActorUid: myUid,
                revealed: false,
                affinityScore: qst.affinityScore || 65,
                confetti: false,
                updatedAtMs: Date.now()
              });
              gs.quizMyAnswer = "";
              gs.quizDraftKey = "";
              rerender();
            }
          })
        ]),
        el("div", { class: "games-btn-row" }, [
          el("button", {
            type: "button",
            class: "btn btn-ghost",
            disabled: !revealed && !bothSubmitted,
            text: `💬 ${gt(lang, "games_quiz_share_chat")}`,
            onclick: () => {
              playSound("MSG_SENT");
              const summary = `[DUELO_PREGUNTAS]: ${q.text}\n• ${myName}: ${mySavedAns.trim() || "—"}\n• ${partnerName}: ${partnerSavedAns.trim() || "—"}`;
              onShareQuizToChat(summary);
            }
          }),
          el("button", {
            type: "button",
            class: "btn btn-ghost",
            disabled: !revealed && !bothSubmitted,
            text: `🫙 ${gt(lang, "games_quiz_save_memory")}`,
            onclick: () => {
              playSound("SUCCESS");
              onSaveQuizToJar(q.text, `${myName}: ${mySavedAns.trim() || "—"}\n${partnerName}: ${partnerSavedAns.trim() || "—"}`);
            }
          })
        ])
      ]);
      body.appendChild(quizCard);
    } else if (gs.selectedGame === "WHEEL") {
      const options = [
        gt(lang, "games_wheel_opt1"),
        gt(lang, "games_wheel_opt2"),
        gt(lang, "games_wheel_opt3"),
        gt(lang, "games_wheel_opt4"),
        gt(lang, "games_wheel_opt5"),
        gt(lang, "games_wheel_opt6")
      ];
      const deg = gs.wheelSpinCount * 360 + 45;
      const wheelCard = el("div", { class: "card games-center-card stack-md" }, [
        el("div", { class: "games-wheel-wrap" }, [
          el("div", {
            class: "games-wheel-disc",
            style: { transform: `rotate(${deg}deg)` }
          }, [
            el("span", { class: "games-wheel-emoji", text: "🎡" })
          ])
        ]),
        el("div", {
          class: "games-wheel-result",
          text: gs.wheelResult || gt(lang, "games_wheel_prompt")
        }),
        el("button", {
          type: "button",
          class: "btn btn-primary",
          text: gt(lang, "games_wheel_spin_btn"),
          onclick: () => {
            playSound("SPIN");
            gs.wheelSpinCount += 1;
            const pick = options[Math.floor(Math.random() * options.length)];
            gs.wheelResult = pick;
            triggerHeartPulse();
            rerender();
          }
        })
      ]);
      body.appendChild(wheelCard);
    } else if (gs.selectedGame === "TIC_TAC_TOE" || gs.selectedGame === "CONNECT_4" || gs.selectedGame === "RPS") {
      const canSync = Boolean(myUid && partnerUid && myUid !== partnerUid && ctx.onSaveTurnGame);
      const assignRoles = (a, b) => {
        if (!a || !b) return [a || "", b || ""];
        return a <= b ? [a, b] : [b, a];
      };
      const [roleA, roleB] = assignRoles(myUid, partnerUid);
      const winsTtt = [[0, 1, 2], [3, 4, 5], [6, 7, 8], [0, 3, 6], [1, 4, 7], [2, 5, 8], [0, 4, 8], [2, 4, 6]];

      const parseMemJson = (gameKey) => {
        const doc = (memories || []).find((m) => m.id === `turngame_${gameKey}`);
        if (!doc || !doc.body) return null;
        try { return JSON.parse(doc.body); } catch { return null; }
      };
      const nameOf = (uid) => (uid === myUid ? myName : partnerName);
      const buildTurnHeader = ({ title, round, statusText, isMyTurn, isOver, myWins, partnerWins, draws }) => {
        return el("div", { class: "turn-header stack-sm" }, [
          el("div", { class: "row-between" }, [
            el("div", {}, [
              el("div", { class: "eyebrow-label", text: `RONDA ${round}` }),
              el("h3", { class: "games-card-title", text: title })
            ]),
            el("span", {
              class: "chip turn-mode-chip",
              text: canSync ? "🔒 Por UID" : "⚠️ Sin vínculo"
            })
          ]),
          el("div", { class: `turn-status-bar ${isOver ? "is-over" : isMyTurn ? "is-mine" : "is-wait"}` }, [
            el("span", { text: statusText }),
            !isMyTurn && !isOver ? el("span", { text: "🔒", "aria-label": "Esperando turno" }) : null
          ]),
          el("div", { class: "turn-score-strip" }, [
            el("div", { class: "turn-score-cell" }, [el("span", { text: myName }), el("strong", { text: String(myWins) })]),
            el("div", { class: "turn-score-cell is-draw" }, [el("span", { text: "Empates" }), el("strong", { text: String(draws) })]),
            el("div", { class: "turn-score-cell" }, [el("span", { text: partnerName }), el("strong", { text: String(partnerWins) })])
          ]),
          gs.turnBlockedMsg ? el("div", { class: "turn-blocked-banner", text: gs.turnBlockedMsg }) : null
        ]);
      };

      if (gs.selectedGame === "TIC_TAC_TOE") {
        const remote = canSync ? parseMemJson("ttt") : null;
        if (remote && (!gs.tttLocalState || (remote.updatedAtMs || 0) >= (gs.tttLocalState.updatedAtMs || 0))) {
          gs.tttLocalState = remote;
        }
        const st = gs.tttLocalState || {
          board: ["", "", "", "", "", "", "", "", ""],
          starterUid: roleA,
          turnUid: roleA,
          currentTurnUid: roleA,
          lastActorUid: "",
          winnerUid: null,
          winLine: [],
          xUid: roleA,
          oUid: roleB,
          wins: {},
          draws: 0,
          round: 1,
          updatedAtMs: 0
        };
        gs.tttLocalState = st;
        const xUid = st.xUid || roleA;
        const oUid = st.oUid || roleB;
        const activeTurnUid = st.currentTurnUid || st.turnUid || xUid;
        const sym = (u) => (u === xUid ? "❤️" : "💋");
        const markOf = (u) => (u === xUid ? "✕" : "○");
        const isOver = Boolean(st.winnerUid);
        const isMyTurn = canSync && !isOver && activeTurnUid === myUid;
        const saveTtt = (next) => {
          if (!canSync) return;
          gs.tttLocalState = next;
          ctx.onSaveTurnGame("ttt", `3 en Raya · R${next.round}`, JSON.stringify(next), "⭕");
        };
        const statusText = !canSync
          ? "🔒 Vincula a tu pareja para jugar por turnos"
          : st.winnerUid === "DRAW"
            ? "¡Empate! Pide revancha 🤝"
            : st.winnerUid
              ? `¡Ganó ${nameOf(st.winnerUid)} (${markOf(st.winnerUid)})!`
              : isMyTurn
                ? `Tu turno (${markOf(myUid)} ${sym(myUid)}) — toca una casilla`
                : `Turno de tu pareja (${markOf(partnerUid)} · ${partnerName})`;

        const grid = el("div", { class: "ttt-grid" }, st.board.map((cell, idx) => {
          const disabled = !canSync || isOver || !isMyTurn || Boolean(cell);
          return el("button", {
            type: "button",
            class: `ttt-cell ${cell ? "is-filled" : ""} ${(st.winLine || []).includes(idx) ? "is-win" : ""} ${disabled && !cell ? "is-locked" : ""}`,
            disabled,
            "aria-label": `cell ${idx + 1}`,
            text: cell ? sym(cell) : "",
            onclick: () => {
              if (!canSync) { gs.turnBlockedMsg = "Falta la sesión o el vínculo de tu pareja."; playSound("ALERT"); rerender(); return; }
              if (isOver) { gs.turnBlockedMsg = "Ronda terminada. Pulsa Revancha."; playSound("ALERT"); rerender(); return; }
              if (activeTurnUid !== myUid) { gs.turnBlockedMsg = `Turno de tu pareja (${partnerName}).`; playSound("ALERT"); rerender(); return; }
              if (st.board[idx]) { playSound("ALERT"); return; }
              gs.turnBlockedMsg = "";
              const mover = myUid;
              const nextBoard = [...st.board];
              nextBoard[idx] = mover;
              let winUid = null;
              let winLine = [];
              for (const line of winsTtt) {
                const [a, b2, c2] = line;
                if (nextBoard[a] && nextBoard[a] === nextBoard[b2] && nextBoard[b2] === nextBoard[c2]) {
                  winUid = nextBoard[a]; winLine = line; break;
                }
              }
              if (!winUid && nextBoard.every(Boolean)) winUid = "DRAW";
              const nextWins = { ...(st.wins || {}) };
              let nextDraws = st.draws || 0;
              if (winUid === "DRAW") { nextDraws += 1; playSound("SUCCESS"); }
              else if (winUid) { nextWins[winUid] = (nextWins[winUid] || 0) + 1; playSound("SUCCESS"); triggerHeartPulse(); }
              else { playSound("TAP"); }
              const nextTurn = winUid ? activeTurnUid : (mover === xUid ? oUid : xUid);
              saveTtt({
                ...st,
                board: nextBoard,
                xUid,
                oUid,
                turnUid: nextTurn,
                currentTurnUid: nextTurn,
                actorUid: mover,
                lastActorUid: mover,
                winnerUid: winUid,
                winLine,
                wins: nextWins,
                draws: nextDraws,
                updatedAtMs: Date.now()
              });
              rerender();
            }
          });
        }));
        body.appendChild(el("div", { class: "card games-center-card stack-md" }, [
          buildTurnHeader({
            title: "3 en Raya por Turnos",
            round: st.round || 1,
            statusText,
            isMyTurn,
            isOver,
            myWins: (st.wins || {})[myUid] || 0,
            partnerWins: (st.wins || {})[partnerUid] || 0,
            draws: st.draws || 0
          }),
          grid,
          el("button", {
            type: "button",
            class: "btn btn-primary",
            disabled: !canSync,
            text: isOver ? "↻ Revancha" : "↻ Reiniciar",
            onclick: () => {
              if (!canSync) return;
              playSound("CARD_OPEN");
              gs.turnBlockedMsg = "";
              const nextStarter = st.starterUid === xUid ? oUid : xUid;
              saveTtt({
                ...st,
                board: ["", "", "", "", "", "", "", "", ""],
                xUid,
                oUid,
                starterUid: nextStarter,
                turnUid: nextStarter,
                currentTurnUid: nextStarter,
                actorUid: myUid,
                lastActorUid: myUid,
                winnerUid: null,
                winLine: [],
                round: (st.round || 1) + 1,
                updatedAtMs: Date.now()
              });
              rerender();
            }
          })
        ]));
      } else if (gs.selectedGame === "CONNECT_4") {
        const ROWS = 6; const COLS = 7;
        const remote = canSync ? parseMemJson("c4") : null;
        if (remote && (!gs.c4LocalState || (remote.updatedAtMs || 0) >= (gs.c4LocalState.updatedAtMs || 0))) {
          gs.c4LocalState = remote;
        }
        const st = gs.c4LocalState || {
          board: Array(ROWS * COLS).fill(""),
          starterUid: roleA,
          turnUid: roleA,
          currentTurnUid: roleA,
          lastActorUid: "",
          winnerUid: null,
          winCells: [],
          p1Uid: roleA,
          p2Uid: roleB,
          wins: {},
          draws: 0,
          round: 1,
          lastDropIdx: -1,
          updatedAtMs: 0
        };
        gs.c4LocalState = st;
        const p1Uid = st.p1Uid || roleA;
        const p2Uid = st.p2Uid || roleB;
        const activeTurnUid = st.currentTurnUid || st.turnUid || p1Uid;
        const isOver = Boolean(st.winnerUid);
        const isMyTurn = canSync && !isOver && activeTurnUid === myUid;
        const em = (u) => (u === p1Uid ? "🔴" : "🟡");
        const dropRow = (board, col) => {
          for (let r = ROWS - 1; r >= 0; r--) if (!board[r * COLS + col]) return r;
          return -1;
        };
        const checkC4 = (board) => {
          const dirs = [[0, 1], [1, 0], [1, 1], [1, -1]];
          for (let r = 0; r < ROWS; r++) {
            for (let c = 0; c < COLS; c++) {
              const t = board[r * COLS + c];
              if (!t) continue;
              for (const [dr, dc] of dirs) {
                const cells = [r * COLS + c];
                let ok = true;
                for (let k = 1; k <= 3; k++) {
                  const nr = r + dr * k; const nc = c + dc * k;
                  if (nr < 0 || nr >= ROWS || nc < 0 || nc >= COLS || board[nr * COLS + nc] !== t) { ok = false; break; }
                  cells.push(nr * COLS + nc);
                }
                if (ok) return { win: t, cells };
              }
            }
          }
          return board.every(Boolean) ? { win: "DRAW", cells: [] } : { win: null, cells: [] };
        };
        const saveC4 = (next) => {
          if (!canSync) return;
          gs.c4LocalState = next;
          ctx.onSaveTurnGame("c4", `Conecta 4 · R${next.round}`, JSON.stringify(next), "🔴");
        };
        const statusText = !canSync
          ? "🔒 Vincula a tu pareja para jugar por turnos"
          : st.winnerUid === "DRAW"
            ? "¡Tablero lleno! Empate 🤝"
            : st.winnerUid
              ? `¡4 en línea! Ganó ${nameOf(st.winnerUid)} ${em(st.winnerUid)}`
              : isMyTurn
                ? `Tu turno ${em(myUid)} — elige columna`
                : `Turno de tu pareja ${em(partnerUid)} (${partnerName})`;

        const dropBar = el("div", { class: "c4-drop-row" }, Array.from({ length: COLS }, (_, c) => {
          const full = dropRow(st.board, c) < 0;
          const disabled = !canSync || isOver || !isMyTurn || full;
          return el("button", {
            type: "button",
            class: `c4-drop-btn ${disabled ? "is-locked" : ""}`,
            disabled,
            text: "▼",
            "aria-label": `Columna ${c + 1}`,
            onclick: () => {
              if (!canSync) { gs.turnBlockedMsg = "Falta la sesión o el vínculo de tu pareja."; playSound("ALERT"); rerender(); return; }
              if (isOver) { gs.turnBlockedMsg = "Partida terminada. Pulsa Revancha."; playSound("ALERT"); rerender(); return; }
              if (activeTurnUid !== myUid) { gs.turnBlockedMsg = `Turno de tu pareja (${partnerName}).`; playSound("ALERT"); rerender(); return; }
              const tr = dropRow(st.board, c);
              if (tr < 0) { playSound("ALERT"); return; }
              gs.turnBlockedMsg = "";
              const mover = myUid;
              const idx = tr * COLS + c;
              const nextBoard = [...st.board];
              nextBoard[idx] = mover;
              const res = checkC4(nextBoard);
              const nextWins = { ...(st.wins || {}) };
              let nextDraws = st.draws || 0;
              if (res.win === "DRAW") { nextDraws += 1; playSound("SUCCESS"); }
              else if (res.win) { nextWins[res.win] = (nextWins[res.win] || 0) + 1; playSound("SUCCESS"); triggerHeartPulse(); }
              else { playSound("TAP"); }
              const nextTurn = res.win ? activeTurnUid : (mover === p1Uid ? p2Uid : p1Uid);
              saveC4({
                ...st,
                board: nextBoard,
                p1Uid,
                p2Uid,
                turnUid: nextTurn,
                currentTurnUid: nextTurn,
                actorUid: mover,
                lastActorUid: mover,
                winnerUid: res.win,
                winCells: res.cells,
                wins: nextWins,
                draws: nextDraws,
                lastDropIdx: idx,
                updatedAtMs: Date.now()
              });
              rerender();
            }
          });
        }));
        const boardEl = el("div", { class: "c4-board" }, st.board.map((cell, idx) =>
          el("div", {
            class: `c4-cell ${cell === p1Uid ? "is-p1" : cell === p2Uid ? "is-p2" : ""} ${(st.winCells || []).includes(idx) ? "is-win" : ""} ${idx === st.lastDropIdx ? "is-last" : ""}`
          })
        ));
        body.appendChild(el("div", { class: "card games-center-card stack-md" }, [
          buildTurnHeader({
            title: "Conecta 4",
            round: st.round || 1,
            statusText,
            isMyTurn,
            isOver,
            myWins: (st.wins || {})[myUid] || 0,
            partnerWins: (st.wins || {})[partnerUid] || 0,
            draws: st.draws || 0
          }),
          dropBar,
          boardEl,
          el("button", {
            type: "button",
            class: "btn btn-primary",
            disabled: !canSync,
            text: isOver ? "↻ Revancha" : "↻ Reiniciar",
            onclick: () => {
              if (!canSync) return;
              playSound("CARD_OPEN");
              gs.turnBlockedMsg = "";
              const nextStarter = st.starterUid === p1Uid ? p2Uid : p1Uid;
              saveC4({
                ...st,
                board: Array(ROWS * COLS).fill(""),
                p1Uid,
                p2Uid,
                starterUid: nextStarter,
                turnUid: nextStarter,
                currentTurnUid: nextStarter,
                actorUid: myUid,
                lastActorUid: myUid,
                winnerUid: null,
                winCells: [],
                lastDropIdx: -1,
                round: (st.round || 1) + 1,
                updatedAtMs: Date.now()
              });
              rerender();
            }
          })
        ]));
      } else {
        const remote = canSync ? parseMemJson("rps") : null;
        if (remote && (!gs.rpsLocalState || (remote.updatedAtMs || 0) >= (gs.rpsLocalState.updatedAtMs || 0))) {
          gs.rpsLocalState = remote;
        }
        const st = gs.rpsLocalState || { round: 1, choices: {}, lastPicks: {}, lastRoundWinnerUid: null, wins: {}, draws: 0, revealed: false, updatedAtMs: 0 };
        gs.rpsLocalState = st;
        const choices = st.choices || {};
        const myPick = choices[myUid];
        const partnerPick = choices[partnerUid];
        const isOver = Boolean(st.revealed);
        const isMyTurn = canSync && !isOver && !myPick;
        const pEmoji = (p) => (p === "rock" ? "✊" : p === "paper" ? "✋" : p === "scissors" ? "✌️" : "❓");
        const pLabel = (p) => (p === "rock" ? "Piedra" : p === "paper" ? "Papel" : p === "scissors" ? "Tijera" : "—");
        const resolveRps = (a, b) => {
          if (a === b) return "DRAW";
          return (a === "rock" && b === "scissors") || (a === "paper" && b === "rock") || (a === "scissors" && b === "paper") ? myUid : partnerUid;
        };
        const saveRps = (next) => {
          if (!canSync) return;
          gs.rpsLocalState = next;
          ctx.onSaveTurnGame("rps", `Piedra, Papel o Tijera · R${next.round}`, JSON.stringify(next), "✌️");
        };
        const statusText = !canSync
          ? "🔒 Vincula a tu pareja para jugar en tiempo real"
          : isOver && st.lastRoundWinnerUid === "DRAW"
            ? `¡Empate en ronda ${st.round}! 🤝`
            : isOver && st.lastRoundWinnerUid
              ? `¡Ganó ${nameOf(st.lastRoundWinnerUid)}! 🏆`
              : !myPick
                ? "Tu turno — elige en secreto"
                : `Elección guardada 🔒 Turno de tu pareja (${partnerName})`;

        body.appendChild(el("div", { class: "card games-center-card stack-md" }, [
          buildTurnHeader({
            title: "Piedra, Papel o Tijera",
            round: st.round || 1,
            statusText,
            isMyTurn,
            isOver,
            myWins: (st.wins || {})[myUid] || 0,
            partnerWins: (st.wins || {})[partnerUid] || 0,
            draws: st.draws || 0
          }),
          el("div", { class: "rps-slots-row" }, [
            el("div", { class: `rps-slot ${isOver && st.lastRoundWinnerUid === myUid ? "is-win" : ""}` }, [
              el("span", { class: "rps-name", text: myName }),
              el("span", { class: "rps-emoji", text: isOver ? pEmoji(st.lastPicks?.[myUid]) : myPick ? pEmoji(myPick) : "❔" }),
              el("span", { class: "rps-sub", text: isOver ? pLabel(st.lastPicks?.[myUid]) : myPick ? "Bloqueado" : "Eligiendo..." })
            ]),
            el("div", { class: `rps-slot ${isOver && st.lastRoundWinnerUid === partnerUid ? "is-win" : ""}` }, [
              el("span", { class: "rps-name", text: partnerName }),
              el("span", { class: "rps-emoji", text: isOver ? pEmoji(st.lastPicks?.[partnerUid]) : partnerPick ? "🔒" : "❔" }),
              el("span", { class: "rps-sub", text: isOver ? pLabel(st.lastPicks?.[partnerUid]) : partnerPick ? "Listo" : "Esperando..." })
            ])
          ]),
          el("div", { class: "rps-picks-row" }, [
            { id: "rock", emoji: "✊", label: "Piedra" },
            { id: "paper", emoji: "✋", label: "Papel" },
            { id: "scissors", emoji: "✌️", label: "Tijera" }
          ].map((opt) => {
            const disabled = !canSync || isOver || Boolean(myPick);
            return el("button", {
              type: "button",
              class: `rps-pick-btn ${disabled ? "is-locked" : ""}`,
              disabled,
              onclick: () => {
                if (!canSync) { gs.turnBlockedMsg = "Falta la sesión o el vínculo de tu pareja."; playSound("ALERT"); rerender(); return; }
                if (isOver) { gs.turnBlockedMsg = "Pulsa Revancha para nueva ronda."; playSound("ALERT"); rerender(); return; }
                if (choices[myUid]) { gs.turnBlockedMsg = `Ya elegiste. Esperando a ${partnerName}.`; playSound("ALERT"); rerender(); return; }
                gs.turnBlockedMsg = "";
                const nextChoices = { ...choices, [myUid]: opt.id };
                if (nextChoices[myUid] && nextChoices[partnerUid]) {
                  const winner = resolveRps(nextChoices[myUid], nextChoices[partnerUid]);
                  const nextWins = { ...(st.wins || {}) };
                  let nextDraws = st.draws || 0;
                  if (winner === "DRAW") { nextDraws += 1; playSound("SUCCESS"); }
                  else { nextWins[winner] = (nextWins[winner] || 0) + 1; playSound("SUCCESS"); triggerHeartPulse(); }
                  saveRps({
                    ...st,
                    choices: {},
                    lastPicks: { [myUid]: nextChoices[myUid], [partnerUid]: nextChoices[partnerUid] },
                    lastRoundWinnerUid: winner,
                    actorUid: myUid,
                    lastActorUid: myUid,
                    wins: nextWins,
                    draws: nextDraws,
                    revealed: true,
                    updatedAtMs: Date.now()
                  });
                } else {
                  playSound("CHIP_SELECT");
                  saveRps({ ...st, choices: nextChoices, actorUid: myUid, lastActorUid: myUid, revealed: false, updatedAtMs: Date.now() });
                }
                rerender();
              }
            }, [el("span", { class: "rps-pick-em", text: opt.emoji }), el("span", { text: opt.label })]);
          })),
          el("button", {
            type: "button",
            class: "btn btn-primary",
            text: isOver ? "↻ Revancha" : "↻ Reiniciar ronda",
            onclick: () => {
              playSound("CARD_OPEN");
              gs.turnBlockedMsg = "";
              gs.rpsLocalTurnUid = safeMe;
              saveRps({
                ...st,
                round: isOver ? (st.round || 1) + 1 : (st.round || 1),
                choices: {},
                revealed: false,
                updatedAtMs: Date.now()
              });
              rerender();
            }
          })
        ]));
      }
    } else if (gs.selectedGame === "MOST_LIKELY") {
      const prompts = [
        gt(lang, "games_likely_1"),
        gt(lang, "games_likely_2"),
        gt(lang, "games_likely_3"),
        gt(lang, "games_likely_4"),
        gt(lang, "games_likely_5")
      ];
      body.appendChild(el("div", { class: "card games-center-card stack-md" }, [
        el("div", { class: "quiz-question-text", text: prompts[gs.likelyIndex % prompts.length] }),
        el("div", { class: "games-btn-row" }, [
          el("button", {
            type: "button",
            class: "btn btn-primary",
            text: myName,
            onclick: () => {
              playSound("TAP");
              gs.likelyVote = myName;
              rerender();
            }
          }),
          el("button", {
            type: "button",
            class: "btn btn-gold",
            text: partnerName,
            onclick: () => {
              playSound("TAP");
              gs.likelyVote = partnerName;
              rerender();
            }
          })
        ]),
        gs.likelyVote ? el("div", { class: "games-vote-pill", text: gt(lang, "games_likely_vote_fmt", gs.likelyVote) }) : null,
        el("button", {
          type: "button",
          class: "btn btn-ghost",
          text: gt(lang, "games_likely_next_btn"),
          onclick: () => {
            playSound("FLIP");
            gs.likelyIndex = (gs.likelyIndex + 1) % prompts.length;
            gs.likelyVote = null;
            rerender();
          }
        })
      ]));
    } else if (gs.selectedGame === "TRUTH_OR_DARE") {
      const truths = [gt(lang, "games_tod_truth1"), gt(lang, "games_tod_truth2"), gt(lang, "games_tod_truth3")];
      const dares = [gt(lang, "games_tod_dare1"), gt(lang, "games_tod_dare2"), gt(lang, "games_tod_dare3")];
      body.appendChild(el("div", { class: "card games-center-card stack-md" }, [
        el("div", { class: "quiz-question-text games-prewrap", text: gs.todResult || gt(lang, "games_tod_prompt") }),
        el("div", { class: "games-btn-row" }, [
          el("button", {
            type: "button",
            class: "btn btn-primary",
            text: `😇 ${gt(lang, "games_tod_truth_btn")}`,
            onclick: () => {
              playSound("FLIP");
              gs.todResult = gt(lang, "games_tod_truth_fmt", truths[Math.floor(Math.random() * truths.length)]);
              rerender();
            }
          }),
          el("button", {
            type: "button",
            class: "btn btn-gold",
            text: `🔥 ${gt(lang, "games_tod_dare_btn")}`,
            onclick: () => {
              playSound("SUCCESS");
              gs.todResult = gt(lang, "games_tod_dare_fmt", dares[Math.floor(Math.random() * dares.length)]);
              triggerHeartPulse();
              rerender();
            }
          })
        ])
      ]));
    } else if (gs.selectedGame === "KISS_BATTLE") {
      const canSync = Boolean(myUid && partnerUid && myUid !== partnerUid && ctx.onSaveTurnGame);
      const doc = (memories || []).find((m) => m.id === "turngame_kiss");
      let remote = null;
      if (doc && doc.body) { try { remote = JSON.parse(doc.body); } catch { remote = null; } }
      if (remote && (!gs.kissState || (remote.updatedAtMs || 0) >= (gs.kissState.updatedAtMs || 0))) {
        gs.kissState = remote;
      }
      const st = gs.kissState || { scores: {}, ownerAUid: myUid || "", ownerBUid: partnerUid || "", round: 1, lastSenderUid: "", lastTapAtMs: 0, updatedAtMs: 0 };
      gs.kissState = st;
      const myScore = Number(st.scores?.[myUid] ?? gs.kissMy ?? 0);
      const partnerScore = Number(st.scores?.[partnerUid] ?? gs.kissPartner ?? 0);
      const sendMyKiss = (targetOwnerUid) => {
        if (!canSync) {
          gs.turnBlockedMsg = "Vincula a tu pareja para jugar el duelo.";
          playSound("ALERT");
          rerender();
          return;
        }
        if (!myUid || myUid !== targetOwnerUid) {
          gs.turnBlockedMsg = "Solo puedes pulsar tu propio botón.";
          playSound("ALERT");
          rerender();
          return;
        }
        gs.turnBlockedMsg = "";
        const nextCount = myScore + 1;
        const nextScores = { ...(st.scores || {}), [myUid]: nextCount, [partnerUid]: partnerScore };
        const nextState = {
          ...st,
          scores: nextScores,
          ownerAUid: myUid <= partnerUid ? myUid : partnerUid,
          ownerBUid: myUid <= partnerUid ? partnerUid : myUid,
          lastSenderUid: myUid,
          senderUid: myUid,
          lastTapAtMs: Date.now(),
          updatedAtMs: Date.now()
        };
        gs.kissState = nextState;
        gs.kissMy = nextCount;
        ctx.onSaveTurnGame("kiss", `Duelo de Besos · R${nextState.round || 1}`, JSON.stringify(nextState), "💋");
        playSound(nextCount % 5 === 0 ? "SUCCESS" : "KISS");
        if (nextCount % 5 === 0) triggerHeartPulse();
        rerender();
      };

      body.appendChild(el("div", { class: "card games-center-card stack-md" }, [
        el("div", { class: "games-card-title", text: gt(lang, "games_kiss_title") }),
        el("div", { class: "games-card-sub", text: canSync ? "Cada uno solo puede pulsar su propio botón 🔒" : "🔒 Vincula a tu pareja para sincronizar el reto" }),
        gs.turnBlockedMsg ? el("div", { class: "turn-blocked-banner", text: gs.turnBlockedMsg }) : null,
        el("div", { class: "kiss-duel-row" }, [
          el("button", {
            type: "button",
            class: `kiss-tap-btn ${!canSync ? "is-locked" : ""}`,
            disabled: !canSync,
            "data-owner-uid": myUid || "",
            onclick: () => sendMyKiss(myUid)
          }, [
            el("div", { class: "kiss-count", text: String(myScore) }),
            el("div", { class: "kiss-label", text: `💋 ${myName} (Tú)` })
          ]),
          el("button", {
            type: "button",
            class: "kiss-tap-btn is-partner is-locked",
            disabled: true,
            "aria-disabled": "true",
            "data-owner-uid": partnerUid || ""
          }, [
            el("div", { class: "kiss-count", text: String(partnerScore) }),
            el("div", { class: "kiss-label", text: `🔒 ${partnerName}` }),
            el("div", { class: "kiss-sub-lock", text: "Botón de tu pareja · Esperando su toque" })
          ])
        ]),
        el("button", {
          type: "button",
          class: "btn btn-ghost",
          disabled: !canSync,
          text: gt(lang, "games_kiss_reset_btn"),
          onclick: () => {
            if (!canSync) return;
            playSound("TAP");
            const nextState = {
              scores: { [myUid]: 0, [partnerUid]: 0 },
              ownerAUid: myUid <= partnerUid ? myUid : partnerUid,
              ownerBUid: myUid <= partnerUid ? partnerUid : myUid,
              round: (st.round || 1) + 1,
              lastSenderUid: myUid,
              lastTapAtMs: Date.now(),
              updatedAtMs: Date.now()
            };
            gs.kissState = nextState;
            gs.kissMy = 0;
            gs.kissPartner = 0;
            ctx.onSaveTurnGame("kiss", `Duelo de Besos · R${nextState.round}`, JSON.stringify(nextState), "💋");
            rerender();
          }
        })
      ]));
    }
  }

  // =========================================================================
  // HUB TAB 1: KARAOKE (KaraokeSection.kt)
  // =========================================================================
  else if (gs.hubTab === 1) {
    const parseLinks = (raw) => {
      const clean = String(raw || "").trim();
      if (!clean) return { yt: "", sp: "" };
      if (clean.includes("||")) {
        const [a, b] = clean.split("||");
        return { yt: (a || "").trim(), sp: (b || "").trim() };
      }
      if (clean.toLowerCase().includes("spotify.com")) return { yt: "", sp: clean };
      return { yt: clean, sp: "" };
    };

    const customSongs = (memories || [])
      .filter((m) => m.memoryType === "karaoke")
      .map((mem) => {
        const parts = String(mem.title || "").split(" — ");
        const { yt, sp } = parseLinks(mem.mediaUrl);
        return {
          id: mem.id,
          isCustom: true,
          title: parts[0] || mem.title,
          artist: parts[1] || gt(lang, "karaoke_default_artist"),
          playlist: (mem.category || "").trim() || gt(lang, "karaoke_default_playlist"),
          lyrics: String(mem.body || "").split("\n").map((l) => l.trim()).filter(Boolean).length
            ? String(mem.body || "").split("\n").map((l) => l.trim()).filter(Boolean)
            : [gt(lang, "karaoke_default_lyric_line")],
          emoji: mem.emoji || "🎤",
          youtubeUrl: yt,
          spotifyUrl: sp
        };
      });

    const allSongs = [...customSongs, ...STARTER_KARAOKE_SONGS];
    const playlists = [ALL_PLAYLIST_KEY, ...Array.from(new Set(allSongs.map((s) => s.playlist)))];
    const filtered = gs.karaokePlaylist === ALL_PLAYLIST_KEY
      ? allSongs
      : allSongs.filter((s) => s.playlist === gs.karaokePlaylist);
    const activeSong = filtered.find((s) => s.id === gs.karaokeActiveId) || filtered[0] || allSongs[0];
    if (activeSong && activeSong.id !== gs.karaokeActiveId) {
      gs.karaokeActiveId = activeSong.id;
      gs.karaokeLineIndex = 0;
    }

    const openYtm = (song) => {
      const safe = song.youtubeUrl && song.youtubeUrl.startsWith("https://")
        ? song.youtubeUrl
        : `https://music.youtube.com/search?q=${encodeURIComponent(`${song.title} ${song.artist}`)}`;
      window.open(safe, "_blank", "noopener,noreferrer");
    };
    const openSp = (song) => {
      const safe = song.spotifyUrl && song.spotifyUrl.startsWith("https://")
        ? song.spotifyUrl
        : `https://open.spotify.com/search/${encodeURIComponent(`${song.title} ${song.artist}`)}`;
      window.open(safe, "_blank", "noopener,noreferrer");
    };

    if (gs.karaokePlaying && activeSong) {
      runtime.karaokeIntervalId = setInterval(() => {
        gs.karaokeLineIndex = (gs.karaokeLineIndex + 1) % Math.max(1, activeSong.lyrics.length);
        rerender();
      }, 3200);
    }

    body.appendChild(el("div", { class: "games-header-row" }, [
      el("div", { class: "games-header-titles" }, [
        el("h3", { class: "games-card-title", text: gt(lang, "karaoke_title") }),
        el("p", { class: "games-card-sub", text: gt(lang, "karaoke_subtitle") })
      ]),
      el("button", {
        type: "button",
        class: "btn btn-primary btn-sm",
        text: `+ ${gt(lang, "karaoke_add_song_btn")}`,
        onclick: () => {
          playSound("CARD_OPEN");
          onOpenAddKaraokeModal();
        }
      })
    ]));

    // Playlist filter chips
    body.appendChild(el("div", { class: "games-chip-row" }, playlists.map((pl) =>
      el("button", {
        type: "button",
        class: `chip games-mini-chip ${gs.karaokePlaylist === pl ? "active" : ""}`,
        text: `🎶 ${pl === ALL_PLAYLIST_KEY ? gt(lang, "hub_filter_all") : pl}`,
        onclick: () => {
          playSound("CHIP_SELECT");
          gs.karaokePlaylist = pl;
          rerender();
        }
      })
    )));

    // Teleprompter Stage
    if (activeSong) {
      const stageCard = el("div", { class: "card karaoke-stage stack-sm" }, [
        el("div", { class: "games-header-row" }, [
          el("div", { class: "karaoke-active-meta" }, [
            el("span", { class: "karaoke-active-emoji", text: activeSong.emoji }),
            el("div", {}, [
              el("div", { class: "games-card-title", text: activeSong.title }),
              el("div", { class: "games-card-sub", text: `${activeSong.artist} · ${activeSong.playlist}` })
            ])
          ]),
          el("button", {
            type: "button",
            class: "btn btn-primary btn-sm",
            text: gs.karaokePlaying ? `⏸ ${gt(lang, "karaoke_pause_btn")}` : `▶ ${gt(lang, "karaoke_sing_btn")}`,
            onclick: () => {
              playSound("TAP");
              gs.karaokePlaying = !gs.karaokePlaying;
              rerender();
            }
          })
        ]),
        el("div", { class: "karaoke-lyrics-box" }, activeSong.lyrics.map((line, idx) =>
          el("button", {
            type: "button",
            class: `karaoke-lyric-line ${idx === gs.karaokeLineIndex ? "active" : ""}`,
            text: line,
            onclick: () => {
              playSound("TAP");
              gs.karaokeLineIndex = idx;
              rerender();
            }
          })
        )),
        gs.karaokeMicNote ? el("div", { class: "karaoke-mic-error", text: gs.karaokeMicNote }) : null,
        el("div", { class: "games-btn-row" }, [
          el("button", {
            type: "button",
            class: `btn ${gs.karaokeRecording ? "btn-danger" : "btn-gold"}`,
            text: gs.karaokeRecording
              ? `⏹ ${gt(lang, "karaoke_send_voice_btn")} (${gs.karaokeRecSec}s)`
              : `🎤 ${gt(lang, "karaoke_record_duet_btn")}`,
            onclick: async () => {
              playSound("TAP");
              const stopAndSend = async () => {
                if (runtime.karaokeRecTimerId) {
                  clearInterval(runtime.karaokeRecTimerId);
                  runtime.karaokeRecTimerId = null;
                }
                gs.karaokeRecording = false;
                const res = await voiceRecorder.stopAndEncode();
                gs.karaokeRecSec = 0;
                if (res && res.base64) {
                  gs.karaokeMicNote = "";
                  await onSendVoiceKaraokeToChat(res.base64, res.durationSec, activeSong.title);
                } else {
                  gs.karaokeMicNote = res?.error === "too_large"
                    ? (lang === "en" ? "Recording too large (max 15s)." : "Grabación muy grande (máx 15s).")
                    : gt(lang, "karaoke_min_1s_msg");
                }
                rerender();
              };
              if (gs.karaokeRecording) {
                await stopAndSend();
              } else {
                const startRes = await voiceRecorder.start({
                  onTick: (sec) => {
                    gs.karaokeRecSec = sec;
                    rerender();
                  },
                  onAutoStop: () => {
                    stopAndSend();
                  }
                });
                if (!startRes?.ok) {
                  gs.karaokeMicNote = startRes?.reason === "unsupported"
                    ? (lang === "en" ? "Voice recording not supported in this browser." : "Este navegador no permite grabar audio.")
                    : gt(lang, "karaoke_mic_perm_needed");
                  rerender();
                  return;
                }
                gs.karaokeMicNote = "";
                gs.karaokeRecording = true;
                gs.karaokeRecSec = 0;
                rerender();
              }
            }
          }),
          el("button", {
            type: "button",
            class: "btn btn-ghost",
            text: `📤 ${gt(lang, "karaoke_invite_btn")}`,
            onclick: () => {
              playSound("MSG_SENT");
              onInviteKaraokeChat(activeSong.title);
            }
          })
        ]),
        el("div", { class: "games-btn-row" }, [
          el("button", {
            type: "button",
            class: "btn karaoke-btn-ytm",
            text: "🎵 YouTube Music",
            onclick: () => {
              playSound("OPEN_LINK");
              openYtm(activeSong);
            }
          }),
          el("button", {
            type: "button",
            class: "btn karaoke-btn-spotify",
            text: "🎧 Spotify",
            onclick: () => {
              playSound("OPEN_LINK");
              openSp(activeSong);
            }
          })
        ]),
        el("div", { class: "games-honest-note", text: gt(lang, "karaoke_ai_omitted_note") })
      ]);
      body.appendChild(stageCard);
    }

    body.appendChild(el("div", { class: "games-label-bold", text: gt(lang, "karaoke_playlist_count_fmt", filtered.length) }));
    const listWrap = el("div", { class: "stack-sm" }, filtered.map((song) =>
      el("div", {
        class: `karaoke-song-item ${activeSong?.id === song.id ? "active" : ""}`,
        onclick: () => {
          playSound("CHIP_SELECT");
          gs.karaokeActiveId = song.id;
          gs.karaokeLineIndex = 0;
          gs.karaokePlaying = false;
          rerender();
        }
      }, [
        el("div", { class: "karaoke-song-info" }, [
          el("span", { text: song.emoji || "🎵" }),
          el("div", {}, [
            el("div", { class: "karaoke-song-title", text: song.title }),
            el("div", { class: "games-card-sub", text: `${song.artist} · ${song.playlist}` })
          ])
        ]),
        el("div", { class: "row-gap" }, [
          el("button", {
            type: "button",
            class: "chat-icon-btn",
            "aria-label": gt(lang, "karaoke_open_ytm_desc"),
            onclick: (e) => {
              e.stopPropagation();
              playSound("OPEN_LINK");
              openYtm(song);
            }
          }, [el("span", { text: "↗" })]),
          song.isCustom
            ? el("button", {
                type: "button",
                class: "chat-icon-btn",
                "aria-label": gt(lang, "karaoke_delete_song_desc"),
                onclick: (e) => {
                  e.stopPropagation();
                  playSound("TAP");
                  onDeleteMemory(song.id);
                }
              }, [el("span", { text: "🗑" })])
            : null
        ])
      ])
    ));
    body.appendChild(listWrap);
  }

  // =========================================================================
  // HUB TAB 2: FITNESS (FitnessActivitiesSection.kt)
  // =========================================================================
  else if (gs.hubTab === 2) {
    const completedSessions = (memories || []).filter((m) => m.memoryType === "fitness" && m.category !== "custom");
    const customChallenges = (memories || [])
      .filter((m) => m.memoryType === "fitness" && m.category === "custom")
      .map((m) => {
        const mins = Math.max(1, Math.min(180, Number(m.eventTimestamp || 15)));
        return {
          id: m.id,
          title: m.title,
          durationMinutes: mins,
          kcalEstimate: mins * 6,
          description: m.body,
          emoji: m.emoji || "🏋️"
        };
      });
    const challenges = [...FITNESS_CHALLENGES, ...customChallenges];
    const active = challenges.find((c) => c.id === gs.fitnessActiveId) || challenges[0];
    if (active && active.id !== gs.fitnessActiveId) {
      gs.fitnessActiveId = active.id;
      gs.fitnessTotalSec = active.durationMinutes * 60;
      gs.fitnessRemSec = active.durationMinutes * 60;
      gs.fitnessRunning = false;
    }

    if (gs.fitnessRunning && gs.fitnessRemSec > 0) {
      runtime.fitnessIntervalId = setInterval(() => {
        gs.fitnessRemSec = Math.max(0, gs.fitnessRemSec - 1);
        if (gs.fitnessRemSec === 0) {
          gs.fitnessRunning = false;
          clearInterval(runtime.fitnessIntervalId);
          runtime.fitnessIntervalId = null;
          playSound("SUCCESS");
          triggerHeartPulse();
          onCompleteWorkout(
            active.title,
            gt(lang, "fitness_auto_complete_fmt", active.durationMinutes, active.kcalEstimate),
            active.emoji
          );
        }
        rerender();
      }, 1000);
    }

    const mins = Math.floor(gs.fitnessRemSec / 60);
    const secs = gs.fitnessRemSec % 60;
    const pad = (n) => String(n).padStart(2, "0");
    const pct = gs.fitnessTotalSec > 0 ? Math.round(((gs.fitnessTotalSec - gs.fitnessRemSec) / gs.fitnessTotalSec) * 100) : 0;

    body.appendChild(el("div", { class: "games-header-row" }, [
      el("div", { class: "games-header-titles" }, [
        el("h3", { class: "games-card-title", text: gt(lang, "fitness_title") }),
        el("p", { class: "games-card-sub", text: gt(lang, "fitness_subtitle_fmt", completedSessions.length) })
      ]),
      el("button", {
        type: "button",
        class: "btn btn-ghost btn-sm",
        text: `+ ${gt(lang, "fitness_btn_challenge")}`,
        onclick: () => {
          playSound("CARD_OPEN");
          onOpenAddFitnessModal();
        }
      })
    ]));

    body.appendChild(el("div", { class: "card fitness-timer-card stack-sm" }, [
      el("div", { class: "karaoke-active-meta" }, [
        el("span", { class: "karaoke-active-emoji", text: active.emoji }),
        el("div", {}, [
          el("div", { class: "games-card-title", text: active.title }),
          el("div", { class: "games-card-sub", text: gt(lang, "fitness_duration_kcal_fmt", active.durationMinutes, active.kcalEstimate) })
        ])
      ]),
      el("p", { class: "fitness-desc", text: active.description }),
      el("div", { class: "fitness-clock", text: `${pad(mins)}:${pad(secs)}` }),
      el("div", { class: "progress-track" }, [
        el("div", { class: "progress-fill", style: { width: `${Math.max(0, Math.min(100, pct))}%` } })
      ]),
      el("div", { class: "games-btn-row" }, [
        el("button", {
          type: "button",
          class: "btn btn-primary",
          text: gs.fitnessRunning ? `⏸ ${gt(lang, "fitness_btn_pause")}` : `▶ ${gt(lang, "fitness_btn_start")}`,
          onclick: () => {
            playSound("TAP");
            gs.fitnessRunning = !gs.fitnessRunning;
            rerender();
          }
        }),
        el("button", {
          type: "button",
          class: "btn btn-ghost",
          text: `✅ ${gt(lang, "fitness_btn_done")}`,
          onclick: () => {
            playSound("SUCCESS");
            gs.fitnessRunning = false;
            gs.fitnessRemSec = active.durationMinutes * 60;
            triggerHeartPulse();
            onCompleteWorkout(
              active.title,
              gt(lang, "fitness_manual_complete_fmt", active.durationMinutes, active.kcalEstimate),
              active.emoji
            );
          }
        })
      ])
    ]));

    body.appendChild(el("div", { class: "stack-sm" }, challenges.map((item) =>
      el("button", {
        type: "button",
        class: `karaoke-song-item ${active.id === item.id ? "active" : ""}`,
        onclick: () => {
          playSound("CHIP_SELECT");
          gs.fitnessActiveId = item.id;
          gs.fitnessTotalSec = item.durationMinutes * 60;
          gs.fitnessRemSec = item.durationMinutes * 60;
          gs.fitnessRunning = false;
          rerender();
        }
      }, [
        el("div", { class: "karaoke-song-info" }, [
          el("span", { style: { fontSize: "1.4rem" }, text: item.emoji }),
          el("div", { style: { textAlign: "left" } }, [
            el("div", { class: "karaoke-song-title", text: item.title }),
            el("div", { class: "games-card-sub", text: gt(lang, "fitness_duration_kcal_fmt", item.durationMinutes, item.kcalEstimate) })
          ])
        ]),
        el("span", { text: "💪" })
      ])
    )));
  }

  return el("div", { class: "view-stack" }, [header, segmented, body]);
}

// ----------------------------------------------------------------------------
// Modals (Weekly Recap, Add Karaoke Song, New Fitness Challenge)
// ----------------------------------------------------------------------------
export function buildWeeklyRecapModal({ el, lang, recap, myName, partnerName, onOpenCapsules, onClose, playSound }) {
  const g = recap.weeklyGoal;
  return el("div", { class: "modal-panel stack-md", role: "dialog", "aria-modal": "true" }, [
    el("div", { class: "modal-header", style: { marginBottom: "0" } }, [
      el("div", {}, [
        el("h3", { class: "modal-title", text: gt(lang, "weekly_recap_title") }),
        el("div", { class: "games-card-sub", text: gt(lang, "weekly_recap_subtitle_fmt", recap.weekKey, recap.activeDaysCount) })
      ]),
      el("button", { type: "button", class: "icon-close", "aria-label": gt(lang, "weekly_recap_close"), text: "✕", onclick: onClose })
    ]),
    el("div", { class: "recap-scroll stack-sm" }, [
      el("div", { class: "recap-summary-box stack-sm" }, [
        el("div", { class: "row-between" }, [
          el("strong", { text: gt(lang, "weekly_goal_card_title") }),
          el("span", { class: "weekly-goal-pill", text: gt(lang, "weekly_goal_progress_fmt", g.totalProgress, g.weeklyTarget) })
        ]),
        el("div", { class: "progress-track" }, [
          el("div", { class: "progress-fill", style: { width: `${Math.round(g.progressFraction * 100)}%` } })
        ]),
        el("div", { class: "games-card-sub", text: gt(lang, "weekly_recap_streak_fmt", recap.sharedStreakDays) }),
        el("div", { class: "games-card-sub", text: gt(lang, "weekly_goal_contribs_fmt", myName, g.myContributions, partnerName, g.partnerContributions) })
      ]),
      el("div", { class: "recap-stat-grid" }, [
        el("div", { class: "recap-stat-tile" }, [
          el("div", { class: "recap-stat-val", text: `💬 ${recap.questionsAnsweredCount}` }),
          el("div", { class: "recap-stat-lbl", text: gt(lang, "weekly_recap_stat_questions") }),
          el("div", { class: "recap-stat-sub", text: gt(lang, "weekly_recap_stat_wildcards_fmt", recap.wildcardAnsweredCount) })
        ]),
        el("div", { class: "recap-stat-tile" }, [
          el("div", { class: "recap-stat-val", text: `💎 ${recap.gamesAndDynamicsCount}` }),
          el("div", { class: "recap-stat-lbl", text: gt(lang, "weekly_recap_stat_games") }),
          el("div", { class: "recap-stat-sub", text: gt(lang, "weekly_recap_stat_3d_fmt", recap.game3dScoreCombined) })
        ]),
        el("div", { class: "recap-stat-tile" }, [
          el("div", { class: "recap-stat-val", text: `💌 ${recap.memoriesAndLettersCount}` }),
          el("div", { class: "recap-stat-lbl", text: gt(lang, "weekly_recap_stat_memories") })
        ]),
        el("div", { class: "recap-stat-tile" }, [
          el("div", { class: "recap-stat-val", text: `🌙 ${recap.sleepNightsCount}` }),
          el("div", { class: "recap-stat-lbl", text: gt(lang, "weekly_recap_stat_sleep") })
        ])
      ]),
      el("div", { class: "recap-info-strip" }, [
        el("div", { text: gt(lang, "weekly_recap_stat_capsules_fmt", recap.unlockedCapsulesCount, recap.pendingTimedCapsulesCount) }),
        el("div", { class: "games-card-sub", text: gt(lang, "weekly_recap_stat_moods_fmt", recap.moodsSharedCount) })
      ]),
      el("div", { class: "games-label-bold", text: gt(lang, "weekly_recap_highlights_title") }),
      recap.highlights.length === 0
        ? el("div", { class: "games-card-sub", text: gt(lang, "weekly_recap_highlights_empty") })
        : el("div", { class: "stack-sm" }, recap.highlights.map((hl) =>
            el("div", { class: "recap-hl-item" }, [
              el("span", { text: hl.emoji }),
              el("span", { text: hl.title })
            ])
          ))
    ]),
    el("div", { class: "row-gap", style: { justifyContent: "flex-end" } }, [
      el("button", { type: "button", class: "btn btn-ghost", text: gt(lang, "weekly_recap_close"), onclick: onClose }),
      el("button", {
        type: "button",
        class: "btn btn-primary",
        text: gt(lang, "weekly_recap_open_capsules"),
        onclick: () => {
          playSound("CARD_OPEN");
          onClose();
          onOpenCapsules();
        }
      })
    ])
  ]);
}

export function buildAddKaraokeModal({ el, lang, onSave, onClose, playSound }) {
  const titleIn = el("input", { type: "text", class: "input", maxlength: 100, placeholder: gt(lang, "karaoke_add_song_name_label") });
  const artistIn = el("input", { type: "text", class: "input", maxlength: 55, placeholder: gt(lang, "karaoke_add_artist_label") });
  const playlistIn = el("input", { type: "text", class: "input", maxlength: 55, value: gt(lang, "karaoke_default_playlist") });
  const ytmIn = el("input", { type: "url", class: "input", placeholder: "https://music.youtube.com/watch?v=..." });
  const spIn = el("input", { type: "url", class: "input", placeholder: "https://open.spotify.com/track/..." });
  const lyricsIn = el("textarea", { class: "textarea", maxlength: 3500, placeholder: gt(lang, "karaoke_add_lyrics_placeholder") });

  return el("div", { class: "modal-panel stack-md", role: "dialog", "aria-modal": "true" }, [
    el("div", { class: "modal-header", style: { marginBottom: "0" } }, [
      el("h3", { class: "modal-title", text: gt(lang, "karaoke_add_dialog_title") }),
      el("button", { type: "button", class: "icon-close", "aria-label": gt(lang, "common_cancel"), text: "✕", onclick: onClose })
    ]),
    el("div", { class: "recap-scroll stack-sm" }, [
      el("div", { class: "field" }, [el("label", { text: gt(lang, "karaoke_add_song_name_label") }), titleIn]),
      el("div", { class: "field" }, [el("label", { text: gt(lang, "karaoke_add_artist_label") }), artistIn]),
      el("div", { class: "field" }, [el("label", { text: gt(lang, "karaoke_add_playlist_label") }), playlistIn]),
      el("div", { class: "field" }, [el("label", { text: gt(lang, "karaoke_add_ytm_label") }), ytmIn]),
      el("div", { class: "field" }, [el("label", { text: gt(lang, "karaoke_add_spotify_label") }), spIn]),
      el("div", { class: "field" }, [el("label", { text: gt(lang, "karaoke_add_lyrics_label") }), lyricsIn])
    ]),
    el("div", { class: "row-gap", style: { justifyContent: "flex-end" } }, [
      el("button", { type: "button", class: "btn btn-ghost", text: gt(lang, "common_cancel"), onclick: onClose }),
      el("button", {
        type: "button",
        class: "btn btn-primary",
        text: gt(lang, "common_save"),
        onclick: async () => {
          const tVal = titleIn.value.trim();
          if (!tVal) {
            playSound("ERROR");
            return;
          }
          playSound("SUCCESS");
          const artist = artistIn.value.trim();
          const combined = artist ? `${tVal} — ${artist}` : tVal;
          const yt = ytmIn.value.trim();
          const sp = spIn.value.trim();
          const mediaUrl = yt && sp ? `${yt}||${sp}` : (yt || sp || null);
          await onSave(
            combined.slice(0, 160),
            playlistIn.value.trim() || gt(lang, "karaoke_default_playlist"),
            lyricsIn.value.trim() || gt(lang, "karaoke_dialog_default_lyrics"),
            mediaUrl
          );
          onClose();
        }
      })
    ])
  ]);
}

export function buildAddFitnessModal({ el, lang, onSave, onClose, playSound }) {
  const nameIn = el("input", { type: "text", class: "input", maxlength: 140, placeholder: gt(lang, "fitness_new_name_label") });
  const minsIn = el("input", { type: "number", class: "input", min: 1, max: 180, value: "15" });
  const descIn = el("input", { type: "text", class: "input", maxlength: 300, placeholder: gt(lang, "fitness_new_desc_label") });

  return el("div", { class: "modal-panel stack-md", role: "dialog", "aria-modal": "true" }, [
    el("div", { class: "modal-header", style: { marginBottom: "0" } }, [
      el("h3", { class: "modal-title", text: gt(lang, "fitness_new_dialog_title") }),
      el("button", { type: "button", class: "icon-close", "aria-label": gt(lang, "common_cancel"), text: "✕", onclick: onClose })
    ]),
    el("div", { class: "field" }, [el("label", { text: gt(lang, "fitness_new_name_label") }), nameIn]),
    el("div", { class: "field" }, [el("label", { text: gt(lang, "fitness_new_minutes_label") }), minsIn]),
    el("div", { class: "field" }, [el("label", { text: gt(lang, "fitness_new_desc_label") }), descIn]),
    el("div", { class: "row-gap", style: { justifyContent: "flex-end" } }, [
      el("button", { type: "button", class: "btn btn-ghost", text: gt(lang, "common_cancel"), onclick: onClose }),
      el("button", {
        type: "button",
        class: "btn btn-primary",
        text: gt(lang, "fitness_new_use_btn"),
        onclick: async () => {
          const title = nameIn.value.trim();
          if (!title) {
            playSound("ERROR");
            return;
          }
          playSound("SUCCESS");
          const mins = Math.max(1, Math.min(180, parseInt(minsIn.value, 10) || 15));
          const desc = descIn.value.trim() || gt(lang, "fitness_new_default_desc");
          await onSave(title, mins, desc);
          onClose();
        }
      })
    ])
  ]);
}
