# Objetos perdidos ITM

## Propósito

Objetos perdidos es un software que se hizo con la intención de automatizar el proceso de perdida/hallazgo de objetos perdidos dentro de la universidad ITM. El proyecto nació al observar la problemática con los objetos perdidos dentro de esta universidad porque es común que los estudiantes encuentren y pierdan constantemente objetos. 

### Descripción 

1. Este proyecto académico pertenece a la materia o tema: Estructura de datos. El software usa específicamente la estructura de listas simples, además El CRUD opera directamente sobre las listas. Se trabaja con el lenguaje de java. 

2. Interfaz: En el código se pueden observar archivos que en su nombre llevan la palabra Swing, cada archivo que contenga esta palabra significa que es un archivo que pertenece al desarrollo de la interfaz, se uso este nombre para distinguirlo de los archivos que pertenecen a la lógica de la estructura de datos.  Al ser un proyecto académico y no contar con mucho tiempo se uso Swing porque es una librería simple y fácil de usar, en este proyecto fue implementada de manera muy simple y con ayuda de la IA, por lo que la interfaz puede requerir mejoras. 

### Funcionamiento en el panel

1. Como estudiante, reporta un termo perdido en la Biblioteca. Escribe «Termo azul» en **Descripción del objeto** y, si recuerdas un detalle reservado como unas iniciales grabadas en la base, añádelo en **Pista de propiedad (opcional)**. Guarda el código que genera el programa, por ejemplo `R58324`.
2. En **Encargado → Hallazgos**, registra un hallazgo con «Termo azul» en **Descripción del objeto**, los rasgos reservados que observes en **Pista de propiedad (opcional)** y un punto de custodia.
3. En **Estudiante**, ingresa tu código y pulsa **Ver objetos en custodia**. Selecciona el hallazgo en la tabla y pulsa **Solicitar revisión del objeto seleccionado**.
4. En **Encargado → Solicitudes**, selecciona la fila y compara las pistas del reporte y del hallazgo en los paneles inferiores. Si comprobaste la propiedad, pulsa **Aprobar**. Si necesitas más información, pulsa **Solicitar evidencia**. Como estudiante, consulta el estado y el punto de custodia una vez aprobado.
5. Como encargado, registra la entrega. Comprueba que el segundo intento se rechaza. Como estudiante, verifica que el reporte está **Resuelto** y que su código ya no permite listar los objetos en custodia. Usa otro reporte activo para verificar que el hallazgo entregado ya no aparece.
6. Crea otros reportes ficticios. Corrige uno por su código y elimina otro marcado como duplicado mientras sigue abierto. Lista los reportes para verificar que los demás permanecen accesibles.

## Demostración de uso de la interfaz

<p align="center">
  <a href="https://www.youtube.com/watch?v=HG-56M7PN_0">
    <img src="https://img.youtube.com/vi/HG-56M7PN_0/hqdefault.jpg"
         width="500" alt="Ver video">
  </a>
</p>

### Estructura del proyecto

| Clase | Responsabilidad |
| `ReporteExtravio` y `ObjetoEncontrado` | Entidades con atributos privados. Un reporte puede vincularse a un hallazgo mediante su código. |
| `ListaSimple<T>` | Lista enlazada manual con cabeza, cola, tamaño y nodos. Inserta al final, recorre, busca y elimina por criterio. |
| `GestorObjetosPerdidos` | Almacena ambos tipos de registro en dos instancias de la lista y aplica las reglas del proceso. |
| `ArchivoRegistros` | Lee los registros al iniciar y guarda los cambios recorriendo las listas enlazadas. |
| `Interfaz_swing`, `PanelEstudiante_swing` y `PanelEncargado_swing` | Ventana y flujos de los dos roles. |
| `FormularioRegistros_swing` y `TablaRegistros_swing` | Formularios y tablas que muestran los registros del gestor. El modelo de tabla usa listas enlazadas manuales. |
| `MenuConsola` y `App` | Menú de terminal y punto de arranque. |

El CRUD se hace presente. Corregir un registro modifica el objeto guardado en su nodo. Eliminar un registro erróneo retira su nodo, mientras que registrar una entrega actualiza el reporte y el hallazgo para conservar el registro. Solo puede haber una aprobación vigente por hallazgo y el programa impide eliminar registros vinculados o devueltos.

#### Desarolladores:

1. Deiber Aguirre Quintero
2. Juan David Lopez Henao

#### Aviso

Este es un proyecto que lleva el nombre del ITM pero hay que mencionar que es de carácter académico, es decir, este no es un software que pertenezca o del que se haga uso en el ITM o su administración.
