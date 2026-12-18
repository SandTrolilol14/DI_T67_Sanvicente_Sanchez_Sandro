# GymFit Manager · Distribución de la aplicación

Autor: Sandro Sanvicente Sánchez · 2.º DAM · Desarrollo de Interfaces

Empaquetado, firma e instalador de GymFit Manager, la aplicación JavaFX rediseñada en la Tarea 6-7, para instalarla en los ordenadores de recepción de GymFit.

## Descarga

- Instalador para Windows: [GymFitManager-Setup-1.0.exe](https://github.com/SandTrolilol14/DI_T67_Sanvicente_Sanchez_Sandro/releases/download/v1.0/GymFitManager-Setup-1.0.exe)
- JAR firmado: [GymFitManager.jar](https://github.com/SandTrolilol14/DI_T67_Sanvicente_Sanchez_Sandro/releases/download/v1.0/GymFitManager.jar)
- Todas las versiones: [Releases](https://github.com/SandTrolilol14/DI_T67_Sanvicente_Sanchez_Sandro/releases)

Requisito: Java 21 instalado en el equipo.

## 1. JAR ejecutable

El JAR se genera con Maven y el plugin maven-shade-plugin, que mete en un único fichero el código, los FXML, la hoja de estilos y las librerías de JavaFX para Windows y Linux.

La clase con el método main es es.medac.sandtrolilol14.gymfit.Launcher. Es una clase que no hereda de Application y solo llama a App.main. Hace falta porque un JAR con JavaFX dentro no arranca si la clase principal hereda directamente de Application: da el error JavaFX runtime components are missing.

Comandos:

```
mvn clean package
java -jar target/GymFitManager.jar
```

![JAR ejecutándose](docs/cap1.png)

## 2. Firma digital

Primero se crea un keystore propio con keytool y después se firma el JAR con jarsigner:

```
keytool -genkeypair -alias sandro -keyalg DSA -keysize 2048 -validity 365 -keystore gymfit.jks -dname "CN=Sandro Sanvicente Sanchez, OU=DAM, O=MEDAC, L=Sevilla, ST=Sevilla, C=ES"
jarsigner -keystore gymfit.jks -signedjar dist/GymFitManager.jar target/GymFitManager.jar sandro
jarsigner -verify -verbose -certs dist/GymFitManager.jar
```

La verificación termina con jar verified. El aviso de certificado autofirmado es normal, porque el certificado lo he generado yo y no una autoridad de certificación.

Conceptos:

- Keystore: fichero protegido con contraseña que guarda las claves privadas y los certificados. Es como un llavero digital. El mío es gymfit.jks y está fuera del repositorio.
- Alias: nombre con el que se identifica una clave dentro del keystore, porque un keystore puede guardar varias. Al firmar se indica qué clave usar con ese nombre. El mío es sandro.
- Fichero .SF: el fichero de firma. Contiene un resumen hash de cada fichero del JAR y del manifiesto. Si alguien cambia cualquier fichero del JAR, el resumen deja de coincidir y la verificación falla.
- Fichero .DSA: contiene la firma digital del fichero .SF hecha con la clave privada, junto con el certificado con la clave pública. Con él se comprueba quién ha firmado y que el .SF no se ha modificado. Su extensión depende del algoritmo de la clave: DSA da .DSA y RSA daría .RSA.

Al firmar con el alias sandro se crean META-INF/SANDRO.SF y META-INF/SANDRO.DSA.

El keystore y su contraseña no se suben al repositorio: el .gitignore excluye los ficheros .jks y .keystore.

## 3. Ejecutable EXE con Launch4j

Configuración en Launch4j, guardada en launch4j-gymfit.xml:

- Basic: salida dist/GymFitManager.exe, JAR dist/GymFitManager.jar e icono dist/gymfit.ico
- Header: tipo GUI, para que no se abra una consola
- JRE: versión mínima 21
- Version Info: versión 1.0.0.0, nombre GymFit Manager y autor

El ejecutable busca Java en JAVA_HOME y en el PATH.

![EXE ejecutándose](docs/cap2.png)

## 4. Instalador con Inno Setup

El script del instalador es gymfit-setup.iss. Copia el .exe, el JAR con las librerías de JavaFX y el icono en la carpeta de instalación, dentro de Program Files.

Datos del instalador:

- Aplicación: GymFit Manager 1.0
- Editor: Sandro Sanvicente Sánchez
- Carpeta por defecto: C:\Program Files\GymFit Manager, que el usuario puede cambiar
- Licencia: dist/licencia.txt
- Accesos directos: menú Inicio y, de forma opcional, escritorio
- Idiomas: español e inglés
- Modo administrador, para instalar para todos los usuarios

### Capturas del asistente

Elección de idioma:

![Idioma](docs/instalacion1.png)

Licencia:

![Licencia](docs/instalacion2.png)

Elección de la carpeta de instalación:

![Carpeta de destino](docs/instalacion3.png)

Tareas adicionales:

![Tareas adicionales](docs/instalacion4.png)

Listo para instalar:

![Listo para instalar](docs/instalacion5.png)

Instalación completada:

![Fin de la instalación](docs/instalacion6.png)

Aplicación instalada y en ejecución:

![Aplicación instalada](docs/ejecucion.png)

### Desinstalación

Se desinstala desde Configuración, Aplicaciones, Aplicaciones instaladas, GymFit Manager, Desinstalar, o desde el acceso Desinstalar del menú Inicio.

![Desinstalar desde Configuración](docs/desinstalacion1.png)

![Confirmación de la desinstalación](docs/desinstalacion2.png)

![Desinstalación completada](docs/desinstalacion3.png)

El aviso final de que algunos elementos no pudieron eliminarse aparece cuando la carpeta de instalación sigue abierta en otro programa. Se puede borrar a mano y no afecta a la desinstalación.

## 5. Paquete Linux DEB

No tengo Linux en el equipo de trabajo, así que describo el proceso con checkinstall en Ubuntu o Debian:

1. Instalar las herramientas: sudo apt install checkinstall openjdk-21-jre
2. Crear un script instalar.sh que copie el JAR a /opt/gymfit-manager, cree el lanzador /usr/local/bin/gymfit-manager con la orden java -jar /opt/gymfit-manager/GymFitManager.jar y añada un acceso en /usr/share/applications/gymfit-manager.desktop.
3. Generar el paquete: sudo checkinstall --pkgname=gymfit-manager --pkgversion=1.0 --maintainer="Sandro Sanvicente Sanchez" --requires=openjdk-21-jre --default sh instalar.sh
4. checkinstall ejecuta el script, registra los ficheros que crea y genera gymfit-manager_1.0-1_amd64.deb.

El mismo JAR sirve en Linux porque incluye las librerías de JavaFX para Linux.

| Acción | Comando |
| --- | --- |
| Instalar | sudo dpkg -i gymfit-manager_1.0-1_amd64.deb |
| Desinstalar | sudo apt-get remove gymfit-manager |
| Limpiar | sudo apt-get clean |
| Purgar | sudo apt-get purge gymfit-manager |

Desinstalar quita el programa pero deja sus ficheros de configuración. Limpiar borra los paquetes descargados que se guardan en la caché de apt. Purgar quita el programa junto con sus ficheros de configuración.

## 6. Distribución y prueba

El instalador y el JAR firmado están publicados en GitHub Releases, en la versión v1.0, con los enlaces del apartado Descarga. He descargado el instalador, lo he instalado, he comprobado que la aplicación arranca y la he desinstalado, como muestran las capturas del apartado 4.

## Uso de IA

He usado Claude como guía paso a paso durante la práctica: para configurar el pom.xml con maven-shade-plugin y la clase Launcher, para que me explicara keytool y jarsigner, para saber qué rellenar en Launch4j y en Inno Setup y para revisar la redacción de este README. También me ha generado el icono de la aplicación y el texto de la licencia.

La creación del keystore, la firma del JAR, el .exe, el instalador, las pruebas de instalación y desinstalación y las capturas las he hecho yo en mi equipo.

## Tarea 6-7

La memoria de la evaluación heurística, el rediseño y el test con usuarios está en docs/DI_T67_Sanvicente_Sanchez_Sandro.pdf.
