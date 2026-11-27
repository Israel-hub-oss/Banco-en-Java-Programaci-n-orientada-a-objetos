# Simulador Bancario en Java

Simulador de banco en consola con clientes, administrador, préstamos y persistencia en un archivo CSV.

## Idea general

Al arrancar, el programa **lee todo el `Clientes.csv` a memoria** y trabaja con una lista de objetos (`ArrayList<Cliente>`) dentro de `Banco`. Cada vez que algo cambia (registro, préstamo, abono, transferencia o depósito), **reescribe el CSV completo** con el estado actual.

El CSV es solo el almacenamiento: durante la ejecución, la fuente de verdad es la lista en memoria.

## Estructura del proyecto

```
proyecto/
├── SimuladorBancarioApp.java
└── banco/
    ├── Banco.java
    ├── Cliente.java
    ├── Cuenta.java
    ├── ArchivoCSV.java
    ├── Iniciar_sesion.java
    ├── Prestamo.java
    └── Validaciones.java
```

## Cómo compilar y ejecutar

Desde la carpeta `proyecto/`:

```bash
javac banco/*.java SimuladorBancarioApp.java
java SimuladorBancarioApp
```

El archivo `Clientes.csv` se crea automáticamente en la carpeta desde donde se ejecuta el programa.

## Usuario administrador

Si no existe ningún administrador, se crea uno por defecto:

| Usuario | Contraseña | Cuenta |
|---------|------------|--------|
| `admin` | `admin123` | 999999 |

## Clases

| Clase | Descripción |
|---|---|
| `SimuladorBancarioApp` | Punto de entrada. Crea un `Banco` y llama a `iniciar()`. |
| `Banco` | Núcleo del programa: menús, login, registro y todas las operaciones. |
| `Cliente` | Datos de una persona: nombre, dirección, teléfono, RFC, usuario, contraseña, rol (`CLIENTE` o `ADMIN`) y su `Cuenta`. |
| `Cuenta` | Número de cuenta, saldo y deuda. |
| `Iniciar_sesion` | Su método `verificarLogin` recorre la lista y devuelve el `Cliente` cuyo usuario y contraseña coinciden (o `null`). |
| `Validaciones` | Lectura de teclado con validación: `leerEntero`, `leerEnteroRango`, `leerDoublePositivo`, `verificarPalabra`, `verificarNumero` y `longitud`. Repite la pregunta hasta que la entrada es válida. |
| `Prestamo` | Métodos estáticos de cálculo: `calcularCuota`, `amortizacion` (resumen) y `amortizacionTabla` (tabla mes a mes). No guarda estado. |
| `ArchivoCSV` | Todo el contacto con el archivo: `cargarCSV`, `guardarCSV`, `crearAdmin` y los auxiliares `csv` y `separarCSV`. |

## Flujo de ejecución

### 1. Arranque

`main` ejecuta `new Banco()`. El constructor crea la lista vacía, el `Scanner`, `Validaciones` e `Iniciar_sesion`, y llama a `ArchivoCSV.cargarCSV(clientes)`.

### 2. Carga del CSV (`cargarCSV`)

- Si `Clientes.csv` no existe, lo crea con el encabezado.
- Si el encabezado no coincide con el formato actual, guarda una copia en `Clientes_respaldo.csv` y empieza con un archivo limpio.
- Lee línea por línea. `separarCSV` divide cada línea respetando las comillas, así una coma dentro de una dirección no rompe las columnas.
- Con cada línea válida crea una `Cuenta` y un `Cliente` y los agrega a la lista. Las líneas dañadas se avisan y se omiten.
- Al final llama a `crearAdmin`: si nadie tiene rol `ADMIN`, crea el usuario por defecto y guarda el CSV.

De vuelta en el constructor, `maxID()` busca el número de cuenta más alto entre los clientes y fija `siguienteID` en ese número más uno, para que las cuentas nuevas no se repitan.

### 3. Menú principal (`iniciar`)

Ofrece iniciar sesión, registrarse o salir.

- **Registro:** `registro()` pide los datos con `Validaciones`:
  - Nombre: solo letras.
  - Teléfono: 10 dígitos.
  - RFC o CURP: de 13 a 18 caracteres.
  - Usuario: único (se comprueba con `usuarioExiste`).
  - Contraseña.

  Crea el `Cliente` con rol `CLIENTE` y su cuenta nueva. Luego `Banco` lo agrega a la lista y llama a `guardarCSV`.
- **Login:** `iniciarSesion()` da 3 intentos usando `verificarLogin`. Según el rol del cliente devuelto, abre `menuAdmin` o `menuCliente`.

### 4. Menú del administrador

Es de solo lectura:

- Ver todos los clientes (`listarClientes`, que omite al admin).
- Buscar un cliente por número de cuenta (`buscarCliente`).

No modifica datos, por lo que no escribe en el CSV.

### 5. Menú del cliente

Cada cliente opera siempre sobre su propia cuenta:

| Opción | Método | Qué hace |
|---|---|---|
| Pedir préstamo | `prestamo` | Pide plazo (1 a 6 años) y monto, muestra el resumen con `Prestamo.amortizacion` y, si el cliente confirma, suma el monto al saldo y la deuda al total. Opcionalmente muestra la tabla con `amortizacionTabla`. |
| Abonar a préstamo | `abonar` | Calcula el interés sobre la deuda; lo que sobra del abono reduce la deuda. Si el abono no cubre ni el interés, se rechaza. |
| Transferir | `transferir` | Pide la cuenta destino, la busca con `buscarCliente` y mueve el dinero si hay saldo suficiente. |
| Autodepósito | `depositar` | Suma el monto al saldo. |

Después de cada una de estas operaciones se llama a `ArchivoCSV.guardarCSV(clientes)`.

### 6. Guardado (`guardarCSV`)

Escribe el encabezado y luego una línea por cada cliente, con las columnas en este orden:

```
Nombre,Direccion,Telefono,RFC,Cuenta,Saldo,Deuda,Usuario,Contrasena,Rol
```

Los textos pasan por `csv()`, que los envuelve en comillas y duplica las comillas internas, de modo que `separarCSV` pueda leerlos de vuelta sin problemas.

## Ciclo completo de datos

```
CSV ──cargarCSV──► ArrayList<Cliente> ──(operaciones)──► ArrayList<Cliente> ──guardarCSV──► CSV
```

Al salir del programa no hace falta guardar nada más: ya se guardó después de cada cambio.

## Usuario admin
#### Usuario para ver la informacion de todos los demas usuarios.

USUARIO
admin

CONTRASEÑA
admin123

NÚMERO DE CUENTA
999999

## Notas

- Las contraseñas se guardan en **texto plano** en el CSV. Es aceptable para un proyecto académico, pero no para uso real.
- La deuda de un préstamo se registra como pago mensual × meses (incluye intereses y seguro), mientras que `abonar` calcula intereses sobre esa deuda y la muestra como "Capital restante". Es una simplificación del modelo.
