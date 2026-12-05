# Lista de tareas: memoria técnica

Aplicación de consola para gestionar tareas agrupadas por proyecto. El proyecto parte de un código con **obsesión por los tipos primitivos** (listas, mapas, enteros y cadenas en toda la lógica) y se ha ido refactorizando hacia un modelo de dominio expresivo, mientras se añadían nuevas funcionalidades.

## Cómo ejecutar y probar

```bash
./run          # compila, empaqueta y arranca la aplicación (Maven + appassembler)
mvn test       # ejecuta la suite de pruebas
```

## Comandos

| Comando | Descripción |
|---|---|
| `view by project` | Lista las tareas agrupadas por proyecto (sustituye al antiguo `show`). |
| `view by date` | Lista las tareas agrupadas por su fecha de creación, de más antigua a más reciente. |
| `view by deadline` | Lista las tareas agrupadas por fecha límite. Las tareas sin fecha aparecen al final, en *No deadline*. |
| `today` | Lista las tareas **pendientes** cuya fecha límite es el día actual. |
| `add project <nombre>` | Crea un proyecto. |
| `add task <proyecto> <descripción> [--id <ID>]` | Añade una tarea. Sin `--id` recibe un número secuencial. |
| `check <ID>` / `uncheck <ID>` | Marca o desmarca una tarea como hecha. |
| `deadline <ID> <yyyy-MM-dd>` | Asigna o reemplaza la fecha límite de una tarea. |
| `delete <ID>` | Elimina permanentemente una tarea. |

**IDs.** Un ID es una cadena de letras y dígitos (`[A-Za-z0-9]+`). Se rechazan los espacios y los caracteres especiales, y no puede haber dos tareas con el mismo ID. Los IDs secuenciales saltan los que ya están ocupados por IDs personalizados.

## Modelo de dominio

**Entidades y agregado**

- `TaskList`: agregado raíz. Expone los comandos (`addProject`, `addTask`, `check`, `delete`…) como operaciones `void`, y las consultas (`viewByProject`, `viewByDeadline`…) a través de un puerto de salida.
- `Project`: entidad interna que agrupa tareas. No es pública.
- `Task`: entidad con identidad (`TaskId`), descripción, estado, fecha de creación y fecha límite opcional.

**Objetos de valor**

| Tipo | Responsabilidad |
|---|---|
| `TaskId` | Identificador. Valida su formato al construirse. |
| `ProjectName` | Nombre de proyecto. |
| `Description` | Descripción de una tarea. |
| `Day` | Día del calendario. Es comparable y puede mostrarse como título de sección. |
| `Deadline` | Fecha límite opcional. Sin fecha se comporta como un valor más; se ordena al final. |
| `Status` | Enumeración: `PENDING` o `DONE`. |
| `SectionTitle` | Título de una sección del listado. |

**Puertos (abstracciones que el dominio necesita del exterior)**

- `CurrentDay`: proporciona el día actual. Permite fijar el reloj en las pruebas.
- `TaskListing`: recibe lo que hay que mostrar (secciones y tareas). El dominio decide *qué* mostrar y la consola decide *cómo*.

## Frontera de los primitivos

El código está organizado en tres paquetes con responsabilidades separadas:

- **`domain`**: no tiene primitivos ni colecciones en firmas de métodos ni valores de retorno. Los datos entran como objetos de valor, y los primitivos sólo aparecen en constructores de los objetos de valor, campos privados y variables locales. Tampoco hay predicados booleanos: la comparación se expresa con `equals` sobre objetos de valor o con operaciones `void` como `describeIfPendingDueOn`.
- **`console`**: infraestructura. Lee la línea de comandos, la interpreta, convierte el texto en objetos de valor y traduce los errores del dominio en mensajes para el usuario. Es el único lugar donde aparecen cadenas, enteros y fechas en formato texto.
- **`Application`**: punto de entrada que conecta la consola con el dominio y el reloj del sistema.

Los errores del dominio son excepciones tipadas (`UnknownProjectException`, `UnknownTaskException`, `DuplicateTaskIdException`, `InvalidTaskIdException`). La consola las convierte en mensajes en un único método (`attempt`). Las excepciones no transportan primitivos: la consola recuerda el texto que escribió el usuario.

Separación comando-consulta: los comandos cambian el estado y no devuelven nada; las consultas no modifican el estado y entregan su resultado a un `TaskListing`.

## Decisiones de diseño

- **Sintaxis de ID personalizado.** `add task` ya admite descripciones con espacios, así que el ID no puede ir en una posición fija sin romper la compatibilidad. Se usa un sufijo opcional `--id <ID>` al final del comando. Un `--id` al final siempre se interpreta como ID.
- **Reemplazo de `show`.** `view by project` reproduce exactamente la salida de `show`. El comando `show` ya no existe.
- **Fecha límite.** Formato `yyyy-MM-dd` (ISO 8601). La tarea muestra `(due yyyy-MM-dd)` sólo si tiene fecha, así que el listado sin fechas es idéntico al original.
- **Fecha de creación.** Se registra al crear la tarea, usando el mismo puerto `CurrentDay`.
- **Idioma de los mensajes.** Se mantienen en inglés, como en el código original. Los comentarios y esta memoria están en castellano.

## Estrategia de pruebas

1. **Caracterización primero.** Antes de tocar el código, `ApplicationTest` fijo el comportamiento original con pruebas de sistema por consola.
2. **Pruebas de aceptación.** `ApplicationTest` ejecuta sesiones completas (entrada de comandos y salida exacta) con el día fijado a 2026-12-03.
3. **Pruebas unitarias del dominio.** `TaskListTest`, `DeadlineTest` y `TaskIdTest` verifican el modelo sin consola, usando un listado de prueba que graba lo que recibe.

## Historial de commits

El historial sigue el ciclo pedido: pruebas, refactorización y nueva funcionalidad.

1. Código base original.
2. Pruebas de caracterización de sistema.
3. Refactorización a modelo de dominio con objetos de valor y consola aislada, con pruebas unitarias.
4. Plazos (`deadline`).
5. Refactorización del listado a secciones genéricas.
6. Tareas del día (`today`).
7. IDs personalizables (`--id`).
8. Refactorización: el dominio no devuelve primitivos.
9. Eliminación (`delete`).
10. Vistas (`view by date`, `view by deadline`, `view by project`).

## Limitaciones conocidas

Estas limitaciones venían del código original y no forman parte de las funcionalidades pedidas:

- `add project` con un nombre ya existente sustituye el proyecto y pierde sus tareas.
- Los comandos sin argumento (por ejemplo `check` solo) terminan con una excepción en lugar de un mensaje.
- Una línea vacía no tiene un tratamiento específico.
