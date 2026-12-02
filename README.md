# Programa 7A

Implementa los requisitos de `7a.pdf`: correlacion r y r2, significancia
bilateral (tail area), beta0 y beta1, prediccion yk y rango, UPI y LPI del 70%.
Java 17 y Maven; no usa librerias estadisticas externas.

## Ejecutar

Desde esta carpeta:

```powershell
mvn clean verify
java -cp target/classes Main
```

Main contiene los valores, no requiere argumentos. Imprime los resultados y
los guarda en `resultado.txt`. La cobertura se genera en
`target/site/jacoco/index.html` y las pruebas en `target/surefire-reports`.

## Reuso

- De 6A: `Gamma`, `DistribucionT` y `OutFile` sin cambios.
- De 6A: `Simpson` y `Busqueda` conservan sus metodos originales y agregan una
  sobrecarga con tolerancia configurable. 7A usa 1e-10; la busqueda integra
  con una tolerancia diez veces menor. Es necesario para areas de cola pequenas.
- De 3A: `Data`, `media` y `EstimacionCorLineal` sin cambios; ya calculaban
  correlacion, coeficientes y prediccion.
- Se conservan las pruebas de integracion, distribucion, busqueda y escritura.
- Nuevos: `AnalisisRegresion`, Main y pruebas de los resultados del PDF.
- POM Maven y Jenkinsfile adaptados de 6A. No se modificaron 3A, 5A ni 6A.

## Procedimiento

Paginas del archivo PDF: requisitos y datos en 4; resultados en 6-7;
significancia en 9 e intervalo de prediccion en 10.

1. La clase reutilizada obtiene beta1 = Sxy/Sxx, beta0 = promedioY -
   beta1*promedioX, r = Sxy/sqrt(Sxx*Syy) y yk = beta0 + beta1*xk.
2. Con dof=n-2 se calcula t=abs(r)*sqrt(dof/(1-r*r)). La significancia es
   1-2*Simpson.integrar(t,dof). Para correlacion perfecta se usa el limite 0.
3. Se calcula sigma=sqrt(sum((y-beta0-beta1*x)^2)/(n-2)).
4. Se reutiliza Busqueda para tCritico=buscar(0.35,n-2).
5. Range=tCritico*sigma*sqrt(1+1/n+(xk-promedioX)^2/Sxx).
   UPI=yk+Range, LPI=yk-Range. No se redondean pasos intermedios.

Se requieren 3 a 342 pares finitos con variacion en X e Y. El limite superior
se hereda de Gamma (dof hasta 340). Las rutinas numericas tienen limites de
iteraciones y segmentos e informan error si no convergen; no son una biblioteca
estadistica general para valores extremos.

## Casos del PDF

| Caso | Datos | yk | Range | UPI | LPI |
|---|---|---:|---:|---:|---:|
| 1 | Proxy vs LOC, tabla 1, xk=386 | 644.4293838 | 230.0017197 | 874.4311035 | 414.4276640 |
| 2 | Proxy vs horas, tabla 1, xk=386 | 60.85800528 | 27.55764748 | 88.41565276 | 33.30035780 |

## Casos personales adaptados

Main ejecuta tres registros (3A, 5A y 6A); 4A no se realizo.
Se usan los puntos medios de las horas estimadas como X. Esto cambia
el significado del proxy respecto al PDF, donde es un tamano estimado en LOC.

| Proyecto | Horas estimadas (punto medio) | LOC totales actuales | Horas finales aproximadas |
|---|---:|---:|---:|
| 3A | 22 (16-28) | 438 | 15 |
| 5A | 29 (22-36) | 348 | 16 |
| 6A | 14 (10-18) | 524 | 18 |

Los totales incluyen produccion y pruebas; 6A incluye 43 lineas de Jenkinsfile.
No representan LOC agregadas/modificadas PSP. Las horas son aproximaciones
retrospectivas, no registros exactos. No se reconstruyen proxies historicos en LOC.

XK_PERSONAL=20 horas es un VALOR DE EJEMPLO para poder ejecutar ambos casos;
no es una estimacion proporcionada por el alumno. Editarlo en Main para evaluar
otro numero de horas. El caso 3 predice LOC totales y el 4 horas finales.
Los casos oficiales 3 y 4 siguen sin poder completarse como exige el PDF;
estas salidas son una adaptacion demostrativa, identificada tambien en consola.
Tres pares dejan un solo grado de libertad: no son base suficiente para
considerar fiables estas predicciones. Los intervalos pueden ser muy amplios.

El PDF tambien pide formularios PSP2.1, estimaciones, tiempos y defectos.
Esos registros personales quedan pendientes; no se generan datos ficticios.

## Jenkins

Conservar la configuracion Windows que funciona para 6A (`Maven3`). Configurar
un nuevo job para el repositorio de 7A con este Jenkinsfile en su raiz.
Build compila, Test ejecuta `mvn verify` (JUnit y JaCoCo), Deliver ejecuta
`java -cp target/classes Main` e imprime todos los resultados; archiva JAR
y `resultado.txt`. Si falla Maven o Main, falla el pipeline. El reporte de
cobertura queda en el workspace; se puede abrir localmente tras `mvn verify`.
No se ha ejecutado este nuevo job en un servidor Jenkins desde aqui.
