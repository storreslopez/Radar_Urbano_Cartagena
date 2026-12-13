# Instalación y operación
Santiago Torres, Estiben Yesid, Jeishler Yepes

Se necesita Java 21 con entorno gráfico. En la carpeta del ejecutable abra una terminal y ejecute `java -jar radar.jar`. La aplicación crea el directorio .radar-urbano-cartagena en el perfil del usuario. Para ensayar sin tocar ese perfil use `java "-Druc.home=ensayo" -jar radar.jar`.

Para compilar use Maven 3.9 y compruebe que `mvn -v` indica Java 21. Ejecute `mvn clean verify` y `mvn javadoc:javadoc`. El primer comando genera target/radar.jar. El equipo necesita red para la primera resolución de dependencias. La ejecución posterior del archivo distribuido es autónoma.

Si falta el mapa base, verifique la conexión y la opción de mostrar calles en Configuración. Pulse F5 para reintentar. Si no hay receptor, use el NMEA simulado. Si falla el inicio consulte logs/app.log y confirme permisos sobre el directorio. No borre la base para intentar repararla. Conserve una copia del directorio y pruebe el ZIP desde un perfil aislado.

En Windows x64, extraiga toda la entrega y abra Iniciar_Radar.cmd en la carpeta 04. Se incluye un entorno Java 21 de uso local. La compilación del código requiere un JDK completo.
