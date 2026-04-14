# Trivia en Red - Sockets Java

Juego de Trivia multijugador en tiempo real usando sockets TCP en Java.

## Descripcion

Aplicacion cliente-servidor que permite jugar a una trivia entre varios jugadores conectados en red local. El servidor gestiona la partida con 5 preguntas tipo test y hasta 10 jugadores simultaneos.

## Estructura del proyecto

```
src/
  Servidor.java      -> Servidor principal (lanza el juego)
  ClientHandler.java  -> Hilo por cada jugador conectado
  Cliente.java        -> Aplicacion del jugador
  Pregunta.java       -> Clase con las preguntas del trivia
```

## Como compilar

```bash
cd src
javac *.java
```

## Como ejecutar

### 1. Iniciar el servidor
```bash
cd src
java Servidor
```
El servidor se iniciara en el puerto 1234 y esperara jugadores.

### 2. Conectar clientes
En otra terminal (o en otro equipo de la red):
```bash
cd src
java Cliente
```
- Introduce la IP del servidor (o Enter para localhost).
- Introduce tu nick.

### 3. Comenzar la partida
En la consola del servidor, escribe:
```
START
```
La trivia comenzara para todos los jugadores conectados.

## Reglas del juego

- **Max jugadores:** 10 simultaneos.
- **Preguntas:** 5 tipo test con 4 opciones (a, b, c, d).
- **Tiempo:** 30 segundos por pregunta.
- **Puntuacion:** +1 punto por respuesta correcta, 0 si incorrecta o tiempo agotado.
- **Ranking:** Se muestra tras cada pregunta y al finalizar la partida.
- **Formato respuesta:** `RESPUESTA|LETRA` (ejemplo: `RESPUESTA|b`).

## Protocolo de comunicacion

| Mensaje | Direccion | Descripcion |
|---------|-----------|-------------|
| `nick` | Cliente -> Servidor | Nombre del jugador |
| `RESPUESTA\|letra` | Cliente -> Servidor | Respuesta a la pregunta |
| `BIENVENIDO\|nick` | Servidor -> Cliente | Confirmacion de conexion |
| `ESPERA` | Servidor -> Cliente | Esperando inicio |
| `INICIO` | Servidor -> Cliente | Comienza la partida |
| `PREGUNTA\|num\|texto\|a\|b\|c\|d` | Servidor -> Cliente | Pregunta con opciones |
| `RANKING\|nick:pts,...` | Servidor -> Cliente | Ranking actual |
| `FIN\|nick:pts,...` | Servidor -> Cliente | Ranking final |
| `GANADOR\|nick con X puntos` | Servidor -> Cliente | Ganador de la partida |

## Tecnologias

- Java (Sockets TCP)
- `ServerSocket` / `Socket`
- `BufferedReader` / `PrintWriter`
- `Thread` (hilos para manejar multiples clientes)
