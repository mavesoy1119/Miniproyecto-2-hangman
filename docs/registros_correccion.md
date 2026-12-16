# Registros de corrección

> Cada registro se reproduce quitando temporalmente la línea que lo corrige. Después de reproducirlo, se vuelve a dejar el código como está y se repite la prueba. Las dos reproducciones se hicieron el 14/12/2026 en Windows 11 con JDK 17 (`mvnw javafx:run`). Las capturas están en [`evidencias/`](evidencias/).

## Corrección 1: las letras de la partida también se escribían en el campo del nombre

**Problema.** Durante la partida, al teclear una letra el juego la procesaba, pero la misma letra aparecía escrita en el campo *Nombre del jugador*.

**Pasos para reproducirlo.**
1. En `HangmanController.onTeclaEscrita()`, comentar `evento.consume();`; en `onNuevaPartida()`, comentar `txtNombre.setDisable(true);`.
2. Ejecutar, escribir «Sara» y pulsar **Enter** dentro del campo (Enter también inicia la partida).
3. Teclear «a» y «z». Hacer clic en el campo del nombre y teclear «e» y «o».

> Al repetir la prueba se vio que el paso 3 necesita el clic en el campo. Si solo se teclea después de iniciar, `panelPartida.requestFocus()` ya le quitó el foco al campo, y las letras no llegan a él ([captura](evidencias/C1a_sin_correccion_enter_y_teclas.jpg)). El problema aparece cuando el campo recupera el foco durante la partida, por ejemplo con un clic.

**Causa.** El filtro de teclado de la escena procesaba la letra, pero no detenía el evento. El evento seguía su camino hasta el control con el foco —el `TextField`— y este también escribía la letra.

**Cambio.** El filtro consume el evento (`evento.consume()`) cuando hay una partida en curso; además, el campo del nombre se deshabilita durante la partida. Al terminar la partida, el campo se vuelve a habilitar.

**Resultado sin la corrección.** Después del clic en el campo, «e» y «o» se procesaron como jugadas (se descubrieron las E y bajó un intento por la O). El campo del nombre quedó en «Saraeo». [Captura](evidencias/C1b_sin_correccion_letras_en_el_nombre.jpg)

**Resultado de la nueva prueba.** Con las dos líneas restauradas se repitieron los mismos pasos. El campo del nombre aparece deshabilitado y sigue mostrando «Sara». El clic sobre él no le da el foco, y las letras solo se procesan como jugadas («Letras probadas: A Z E O»). [Captura](evidencias/C1c_con_correccion_nombre_deshabilitado.jpg)

**Enlace al cambio:** [`HangmanController.java` línea 117 (`txtNombre.setDisable(true)`)](https://github.com/mavesoy1119/Hangman/blob/main/src/main/java/org/example/hangman/controller/HangmanController.java#L117) y [línea 132 (`evento.consume()`)](https://github.com/mavesoy1119/Hangman/blob/main/src/main/java/org/example/hangman/controller/HangmanController.java#L132)

## Corrección 2: la barra espaciadora reiniciaba la partida sin avisar

**Problema.** Con una partida a medias, al pulsar la barra espaciadora aparecía el mensaje de tecla inválida, pero un instante después las casillas quedaban vacías y los intentos volvían a 6 de 6: la partida se había reiniciado y se perdía el avance.

**Pasos para reproducirlo.**
1. En `HangmanController.onNuevaPartida()`, comentar la última línea: `panelPartida.requestFocus();`.
2. Ejecutar, escribir el nombre y pulsar **Nueva partida con el mouse**.
3. Teclear «a» y «e» (aparecen letras) y luego pulsar la barra espaciadora.

**Causa.** Después del clic, el foco se queda en el botón **Nueva partida**. El filtro del controlador consume el evento `KEY_TYPED` del espacio, pero un `Button` de JavaFX se activa con los eventos `KEY_PRESSED`/`KEY_RELEASED` de la barra espaciadora, que el filtro no toca. El botón se "pulsaba" solo y ejecutaba `onNuevaPartida()` otra vez.

**Cambio.** Al iniciar la partida se pasa el foco al panel de la palabra (`panelPartida.requestFocus()`; en el FXML el panel tiene `focusTraversable="true"`). Así ninguna tecla activa el botón por accidente; para reiniciar hay que pulsarlo de forma explícita.

**Resultado sin la corrección.** Había una partida de 11 letras con la A y la E descubiertas y el botón **Nueva partida** resaltado con el foco ([captura](evidencias/C2a_sin_correccion_antes_del_espacio.jpg)). Al pulsar la barra espaciadora se perdió el avance y empezó otra partida de 8 letras, con 6 de 6 intentos y sin letras probadas ([captura](evidencias/C2b_sin_correccion_espacio_reinicia.jpg)).

**Resultado de la nueva prueba.** Con la línea restaurada se repitieron los mismos pasos. Tras «a» y «e» la partida mostraba la A y 5 de 6 ([captura](evidencias/C2c_con_correccion_antes_del_espacio.jpg)). Al pulsar la barra espaciadora solo apareció en rojo «Esa tecla no es una letra. No se descuentan intentos.». La partida siguió igual: misma palabra, la A descubierta, 5 de 6 y «Letras probadas: A E» ([captura](evidencias/C2d_con_correccion_espacio_no_reinicia.jpg)).

**Enlace al cambio:** [`HangmanController.java` línea 124 (`panelPartida.requestFocus()`)](https://github.com/mavesoy1119/Hangman/blob/main/src/main/java/org/example/hangman/controller/HangmanController.java#L124)
