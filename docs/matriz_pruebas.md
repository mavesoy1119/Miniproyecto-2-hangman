# Matriz de pruebas

Hay dos grupos de pruebas:

- **Modelo:** pruebas automáticas con JUnit (`./mvnw test`), con palabras y archivos controlados en carpetas temporales. No necesitan abrir la ventana.
- **Interfaz:** se juegan desde la ventana siguiendo los escenarios del enunciado. La columna *Evidencia* enlaza la captura o el minuto del video.

> Para las pruebas de interfaz con una sola palabra, se reemplaza temporalmente el contenido de `palabras.txt` por esa palabra y se restaura al terminar.

## Pruebas del modelo (JUnit)

| # | Condiciones iniciales | Acción | Resultado esperado | Resultado observado | Evidencia |
|---|---|---|---|---|---|
| M1 | Partida nueva con «palabra» | Revisar casillas e intentos | 7 casillas vacías, 6 intentos, estado EN_CURSO | 7 casillas vacías, 6 intentos, EN_CURSO | `PartidaTest.nuevaPartidaEmpiezaConCasillasVaciasYSeisIntentos` |
| M2 | Partida con «palabra» | Probar «a» | «_ a _ a _ _ a», aparece 3 veces, intentos sin cambio | «_ a _ a _ _ a», 3 apariciones, 6 intentos | `letraRepetidaEnLaPalabraSeRevelaEnTodasSusPosiciones` |
| M3 | Partida con «palabra» | Probar «A» y luego «a» | La mayúscula cuenta como la misma letra; la segunda es repetida | ACIERTO y luego REPETIDA | `mayusculaCuentaComoLaMismaLetra` |
| M4 | Partida con «palabra», 6 intentos | Probar «z» por primera vez | FALLO; intentos 6 → 5 | FALLO; 5 intentos | `letraIncorrectaPorPrimeraVezDescuentaUnIntento` |
| M5 | «z» ya probada, 5 intentos | Probar «z» otra vez; probar «p» dos veces | REPETIDA; intentos siguen en 5 | REPETIDA; 5 intentos | `letraYaProbadaNoDescuentaIntentos` |
| M6 | Partida con «palabra», 6 intentos | Enviar «5», «#», espacio, «á», Enter, Retroceso, vacío, «ab» | INVALIDA en todos; intentos siguen en 6; ninguna letra registrada | INVALIDA en los 8; 6 intentos; 0 letras probadas | `datoInvalidoNoDescuentaIntentos` |
| M7 | Partida con «palabra» | x, p, a, l, b, r | VICTORIA con 1 error | VICTORIA, 1 error | `victoriaAlRevelarTodaLaPalabra` |
| M8 | Partida con «palabra» | Seis letras que no están (q, w, e, t, y, u) | Tras 5 errores sigue en curso; al sexto, DERROTA, 0 intentos y casillas con la palabra | En curso con 1 intento; luego DERROTA, 0 intentos, casillas P…R | `derrotaAlSextoErrorYSeRevelaLaPalabra` |
| M9 | Partida ganada con «sol» | Probar «z» | PARTIDA_TERMINADA; estado, errores y letras sin cambio | PARTIDA_TERMINADA; VICTORIA, 0 errores, 3 letras | `despuesDelResultadoNoSeProcesanMasJugadas` |
| M10 | — | Validar «», «   », null, «Sara,Lopez», «Sara», «Juan Angel» | Los cuatro primeros con error; los dos últimos válidos | Igual al esperado | `validacionDelNombre` |
| M11 | `palabras.txt` con «palabra», línea vacía, «  banana  », «sol» | Leer palabras | [palabra, banana, sol] | [palabra, banana, sol] | `ArchivosTest.leePalabrasIgnorandoLineasEnBlanco` |
| M12 | `palabras.txt` con una sola palabra | Elegir al azar 20 veces | Siempre «palabra» | Siempre «palabra» | `archivoDeUnaSolaPalabraSiempreEligeEsaPalabra` |
| M13 | `palabras.txt` no existe | Leer | Error «No se encontró…» | Error «No se encontró palabras…» | `palabrasAusenteDaError` |
| M14 | `palabras.txt` solo con líneas en blanco | Leer | Error «… está vacío» | Error «está vacío» | `palabrasVacioDaError` |
| M15 | `palabras.txt` es una carpeta (no se puede leer) | Leer | Error «No se pudo leer…» | Error «No se pudo leer» | `palabrasIlegibleDaError` |
| M16 | `historial.txt` no existe | Guardar dos partidas y leer | Se crea; 2 líneas en orden; la primera se conserva | «Sara,palabra,Victoria,2» y «Juan,banana,Derrota,6» | `historialAgregaUnaLineaPorPartidaYConservaLasAnteriores` |
| M17 | Partida «sol» ganada con 1 error | Armar la línea del historial | «Sara,sol,Victoria,1» | «Sara,sol,Victoria,1» | `registroSeArmaDesdeUnaPartidaTerminada` |
| M18 | `historial.txt` con una línea válida y dos dañadas | Leer | Solo 1 registro | 1 registro | `lineasMalFormadasSeOmitenAlLeer` |
| M19 | `historial.txt` es una carpeta (no se puede escribir) | Guardar | Error «No se pudo guardar…» | Error «No se pudo guardar» | `falloAlGuardarHistorialDaError` |

Resultado de la ejecución (14/12/2026, `mvnw test` con JDK 17): **20 de 20 pruebas pasan** (`ArchivosTest`: 9, `PartidaTest`: 11), `BUILD SUCCESS`.

## Pruebas de la interfaz

Fecha: 14/12/2026 · Equipo donde se probó: portátil con Windows 11, JDK 17 (Amazon Corretto 17.0.20.1), IntelliJ IDEA 2026.2.2

Para I1–I11, I16 e I19, `palabras.txt` contenía solo «palabra». `historial.txt` ya tenía una partida anterior (`JUAN,pelota,Victoria,3`). Al terminar se restauraron los dos archivos. Las capturas están en [`evidencias/`](evidencias/).

| # | Condiciones iniciales | Acción | Resultado esperado | Resultado observado | Evidencia |
|---|---|---|---|---|---|
| I1 | `palabras.txt` solo con «palabra» | Nombre «Sara», Nueva partida | 7 casillas vacías, «Intentos restantes: 6 de 6», «Pulsa una letra en el teclado» | 7 casillas vacías, «Intentos restantes: 6 de 6», «Pulsa una letra en el teclado» y «La palabra tiene 7 letras.». El campo del nombre queda deshabilitado. **Pasa** | [I1](evidencias/I1_nueva_partida.png) |
| I2 | Igual que I1 | Teclear «a» (sin escribir en ningún campo) | Casillas `_ A _ A _ _ A`; «La letra A aparece 3 veces.»; intentos 6 de 6 | `_ A _ A _ _ A`; «La letra A aparece 3 veces.»; 6 de 6; «Letras probadas: A». **Pasa** | [I2](evidencias/I2_letra_repetida_a.jpg) |
| I3 | Partida en curso, 6 intentos | Teclear «z» | «La letra Z no está…»; intentos 6 → 5; «Letras probadas: A Z» | «La letra Z no está en la palabra. Pierdes un intento.»; 5 de 6; «Letras probadas: A Z». **Pasa** | [I3](evidencias/I3_letra_incorrecta_z.jpg) |
| I4 | «z» ya probada, 5 intentos | Teclear «z» otra vez | «Ya probaste la letra Z…»; intentos siguen en 5 | «Ya probaste la letra Z. No se descuentan intentos.»; sigue en 5 de 6. **Pasa** | [I4](evidencias/I4_letra_ya_probada_z.jpg) |
| I5 | Partida en curso, 5 intentos | Teclear «7», «#» y Enter | Mensaje de dato inválido en rojo; intentos siguen en 5 | «7» y «#»: «no es válido: usa letras de la A a la Z, sin tildes…» en rojo. Enter: «Esa tecla no es una letra…» en rojo. Siempre 5 de 6. **Pasa** | [7](evidencias/I5a_dato_invalido_7.jpg) · [#](evidencias/I5b_dato_invalido_numeral.jpg) · [Enter](evidencias/I5c_tecla_enter.jpg) |
| I6 | Partida en curso | Completar la palabra | «Victoria»; palabra revelada; «Resultado guardado…» | Tras p, l, b, r: `P A L A B R A`, «Victoria», «La palabra era: PALABRA · Errores: 1», «Resultado guardado…». **Pasa** | [I6](evidencias/I6_victoria.jpg) |
| I7 | Partida ganada | Teclear otra letra | Nada cambia en pantalla | Se tecleó «x»: la pantalla no cambió y las letras probadas siguen siendo A Z P L B R. **Pasa** | [I7](evidencias/I7_tecla_despues_de_victoria.jpg) |
| I8 | I7 terminada | Ver historial | Aparece la partida una sola vez | «Partidas guardadas: 2»: la anterior (JUAN, pelota) y `sara, palabra, Victoria, 1` una sola vez. **Pasa** | [I8](evidencias/I8_historial_tras_victoria.jpg) |
| I9 | Partida nueva | Seis letras incorrectas | «Derrota»; palabra revelada (letras no adivinadas en rojo); 0 de 6 | Nueva partida reinició casillas, letras e intentos (6 de 6). Tras q, w, e, t, y, u: «Derrota», `P A L A B R A` en rojo, «Errores: 6». En lugar de «0 de 6» se muestra «Errores: 6». **Pasa** | [inicio](evidencias/I9a_nueva_partida_reiniciada.jpg) · [derrota](evidencias/I9b_derrota.jpg) |
| I10 | Partida perdida | Teclear otra letra y volver a Ver historial | No cambia la partida ni aparece otro registro | «x» no cambió nada. Historial: 3 partidas y la derrota aparece una vez. Al consultarlo otra vez siguen siendo 3. **Pasa** | [tecla](evidencias/I10a_tecla_despues_de_derrota.jpg) · [historial](evidencias/I10b_historial_tras_derrota.jpg) · [otra vez](evidencias/I10c_historial_consultado_otra_vez.jpg) |
| I11 | Dos partidas terminadas | Ver historial y abrir `historial.txt` | Una línea por partida; se conservó la primera | El archivo tiene 3 líneas en orden: `JUAN,pelota,Victoria,3`, `sara,palabra,Victoria,1`, `sara,palabra,Derrota,6`. Se conservó la anterior. **Pasa** | [historial.txt](evidencias/I11_historial.txt) |
| I12 | Borrar `historial.txt` | Ver historial | «Todavía no hay partidas guardadas.» | Aviso «Todavía no hay partidas guardadas.» **Pasa** | [I12](evidencias/I12_historial_inexistente.jpg) |
| I13 | — | Nueva partida con nombre vacío | «Escribe el nombre del jugador…»; no inicia | «Escribe el nombre del jugador antes de iniciar.» en rojo; no inicia. **Pasa** | [I13](evidencias/I13_nombre_vacio.jpg) |
| I14 | — | Nueva partida con «Sara,Lopez» | «El nombre no puede contener comas.»; no inicia | «El nombre no puede contener comas.» en rojo; no inicia. **Pasa** | [I14](evidencias/I14_nombre_con_coma.jpg) |
| I15 | Renombrar `palabras.txt` | Nueva partida | «No se encontró palabras.txt…»; Nueva partida sigue disponible | «No se pudo iniciar la partida.» y «No se encontró palabras.txt…»; Nueva partida disponible. **Pasa**, con dos detalles: sigue visible «La palabra era: PALABRA · Errores: 6» de la partida anterior, y el mensaje se corta con «…» | [I15](evidencias/I15_palabras_ausente.jpg) |
| I16 | Restaurar el archivo después de I15 | Nueva partida | La partida inicia sin cerrar el juego | La partida inicia (7 casillas, 6 de 6) sin reiniciar la aplicación. **Pasa** | [I16](evidencias/I16_palabras_restaurado.jpg) |
| I17 | `palabras.txt` vacío | Nueva partida | «palabras.txt está vacío…» | «palabras.txt está vacío. Agrega palabras y pulsa Nueva partida para reintentar.» Al teclear «a» después no se procesa nada. **Pasa** | [I17](evidencias/I17_palabras_vacio.jpg) |
| I18 | `palabras.txt` inaccesible (en Windows: crear una carpeta llamada `palabras.txt`; en macOS/Linux: `chmod 000 palabras.txt`) | Nueva partida | «No se pudo leer palabras.txt…» | «No se pudo leer palabras.txt. Revisa el archivo y pulsa Nueva partida para …» (el mensaje se corta). **Pasa** | [I18](evidencias/I18_palabras_inaccesible.jpg) |
| I19 | `historial.txt` reemplazado por una carpeta con ese nombre | Terminar una partida | Mensaje de error de guardado; «Victoria»/«Derrota» y la palabra siguen visibles | «Victoria», `P A L A B R A` y «Errores: 0» siguen visibles, con «No se pudo guardar el resultado en historial.txt…» en rojo (el mensaje se corta). **Pasa** | [I19](evidencias/I19_fallo_al_guardar_historial.jpg) |

**Resultado:** las 19 pruebas de interfaz pasan.

**Mejoras pendientes observadas:**
- Los mensajes largos (I15, I18, I19) se cortan con «…» porque la etiqueta no hace salto de línea.
- Cuando Nueva partida falla por un problema con `palabras.txt` (I15), queda visible una línea de la partida anterior.
