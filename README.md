# Analizador de Puntos de función (FPA) con IA

Sistema para analizar user Stories, clasificar tipos de funciones, asignar complejidad y calcular los puntos de función, para finalmente mostrar los resultados en un frontend. 
Se construyó el backend con: Spring boot + WebClient + IA (modelo en google Colab)

### Estado actual 

El sistema esta funcional, con las siguientes caracteristicas: 
#### Backend (Spring Boot) 
- Endpoint principal que recibe User Stories y las envía a un modelo IA externo usando WebClient. 
- Separación clara en: 
  - DTOs de request/response 
  - Services para análisis y comunicación con el modelo 
- Manejo de errores implementado: 
  - Validación del campo user_stories 
  - Manejo de exceptions del WebClient 
- Configuración mediante .env  
- WebClient configurable dinámicamente con variables externas 
- Arquitectura preparada para futuras extensiones (historial de analisi, autenticacion, calculo de esfuerzo estimado, etc). 
#### Modelo de IA en google colab 
- Se envía un prompt con user stories y el modelo devuelve: 
- lista de funciones detectadas 
- Clasificacion de funciones(EI,EO,EQ, ILF, EIF) 
- Complejidad (baja, media, alta) 
- Se implementó una función para limpiar y extraer el JSON válido, eliminando texto adicional generado por el modelo (por ejemplo "Human:" o "Assistant:").


### Tecnologías utilizadas
#### Backend
- Spring Boot 3
- WebClient
- Jakarta Validation (@NotEmpty)
- Jackson 
- Lombok 
- .env para configuraciones

#### Modelo IA

- Qwen
- Google Colab
- Ngrok
- FastApi

### Configuraciones

Configuración del entorno (.env)

El backend utiliza variables externas para configurar la URL del modelo IA.
En el archivo .env se debe agregar:
```
URL={your:url:generate}
```
Esta variable será utilizada por el WebClient para enviar las User Stories al modelo desplegado en Google Colab o Ngrok.

### Ejecución del modelo IA (Google Colab)
Dentro del archivo API_Model.ipynb se encuentra todo el código necesario para levantar el modelo de análisis FPA en Google Colab.

En google colab se debe ir a Entorno de ejecución > Cambiar tipo de entorno de ejecución > Acelerador de hardware > GPU T4.

### Configuración de credenciales externas

El notebook requiere configurar los siguientes tokens:

#### Token de Hugging Face

Necesario para descargar y utilizar el modelo (por ejemplo Qwen3-4B-Instruct).
Debe configurarse en el entorno del notebook usando:
```
os.environ["HF_TOKEN"] = "your_token"
```
Luego pegar el token privado.
#### Token de Ngrok

Ngrok permite exponer la API del modelo a Internet para que el backend la consuma.
Debe configurarse con:
```
!ngrok config add-authtoken "Your_token"
```
Finalmente, el notebook generará una URL pública como: "https://xxxxxx.ngrok-free.app/"
La cual debe pegarse en el .env