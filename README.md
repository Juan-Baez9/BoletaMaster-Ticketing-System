#  BoletaMaster — Plataforma de Boletería y Mercado Secundario

Aplicación de escritorio desarrollada en **Java** con interfaz gráfica en **Java Swing / Java 2D**, diseñada bajo principios de **Programación Orientada a Objetos (POO)** para la gestión integral de eventos, emisión de tiquetes digitales con validación QR y un marketplace de reventa con sistema de contraofertas.

---

##  Características Principales

* **Cartelera Interactiva en Vivo:** Visualización de eventos programados con cálculo dinámico de aforo, porcentaje de ocupación y recaudo acumulado en tiempo real.
* **Control de Acceso por Roles:** Autenticación diferenciada para **Clientes**, **Organizadores** y **Administradores**.
* **Pase Digital y Código QR:** Generación gráfica estilo *boarding pass* con código QR único listo para escaneo (`util.qrcodegen`) y bloqueo automático de reventa tras la impresión.
* **Marketplace P2P (Compra Directa y Contraofertas):**
  * Publicación y cancelación de tiquetes disponibles por parte de los clientes.
  * Compra directa con validación atómica de saldo en vivo y transferencia inmediata de propiedad.
  * Flujo completo de envío, aceptación o rechazo de contraofertas.
  * Auditoría global de ofertas activas y cancelación administrativa.
* **Persistencia Desacoplada en JSON:** Almacenamiento estructurado de usuarios, eventos, tiquetes, ofertas y registro de auditoría (`data/`).

---

##  Capturas de la Interfaz

| Inicio y Cartelera en Vivo | Panel de Cliente y Saldo en Vivo |
| :---: | :---: |
| ![Inicio y cartelera](docs/screenshots/01-inicio-cartelera.png) | ![Panel de cliente](docs/screenshots/02-cliente-marketplace.png) |

| Pase Digital y Código QR | Auditoría de Administrador |
| :---: | :---: |
| ![Pase digital con QR](docs/screenshots/03-boleto-qr.png) | ![Panel de administrador](docs/screenshots/04-admin-auditoria.png) |

---

##  Arquitectura del Proyecto

```text
BoletaMaster-Ticketing-System/
├── data/                     # Persistencia JSON (usuarios, eventos, tiquetes, marketplace y logs)
├── doc/                      # Documentación Javadoc generada
├── docs/
│   ├── screenshots/          # Capturas de pantalla de la interfaz
│   └── uml/                  # Diagramas UML y de secuencia del sistema
└── src/
    ├── Cliente/              # Modelos de Cliente, Organizador y Administrador
    ├── eventos/              # Gestión de eventos, localidades y métricas de venta
    ├── gui/                  # Interfaz gráfica en Java Swing (BoletaMasterUI, QRUtils)
    ├── manager/              # Fachada principal del sistema y persistencia (BoletaMasterSystem)
    ├── marketPlace/          # Lógica de ofertas, contraofertas y transacciones atómicas
    ├── tiquetes/             # Jerarquía de tiquetes y generación de DatosImpresion
    └── Tests/                # Pruebas unitarias automatizadas con JUnit 5