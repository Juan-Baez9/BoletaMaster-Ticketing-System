#  BoletaMaster — Ticketing & Resale Marketplace System

Sistema integral de gestión de boletería, eventos y mercado secundario (reventa con ofertas y contraofertas) desarrollado en **Java** bajo principios de Programación Orientada a Objetos (POO), arquitectura por capas y persistencia desacoplada en JSON.

---

##  Vista Previa del Sistema

| Emisión de Tiquete y Código QR | Inicio y Catálogo de Eventos |
| :---: | :---: |
| ![Tiquete QR](docs/screenshots/01-ticket-qr.png) | ![Inicio](docs/screenshots/02-login-eventos.png) |

| Marketplace de Reventa | Auditoría y Administración |
| :---: | :---: |
| ![Marketplace](docs/screenshots/03-marketplace.png) | ![Admin](docs/screenshots/04-admin-panel.png) |

---

## 🚀 Características Principales

* **Gestión Multi-Rol:** Vistas y permisos diferenciados para **Clientes**, **Organizadores** y **Administradores**.
* **Ciclo de Vida de Tiquetes & QR:** Soporte para tiquetes básicos, múltiples, de temporada y paquetes Deluxe, con generación nativa de códigos QR (`util.qrcodegen`) para validación e impresión.
* **Marketplace de Reventa:** Publicación de ofertas en mercado secundario, flujo de negociación mediante contraofertas (`ContraOferta`), auditoría administrativa y registro de transacciones.
* **Persistencia Desacoplada:** Capa de acceso a datos basada en interfaces (`IPersistenciaEventos`, `IPersistenciaTiquetes`, `IPersistenciaUsuarios`, `IPersistenciaVenues`) con serialización JSON.
* **Auditoría y Logs:** Registro cronológico de operaciones críticas del sistema (`LogSistema`).
* **Pruebas Unitarias:** Suite de pruebas automatizadas con **JUnit** para validar lógica del Marketplace, transferencias e impresión.

---

##  Arquitectura y Tecnologías

* **Lenguaje:** Java (JDK 17 / 21)
* **Interfaz Gráfica:** Java Swing (`gui.BoletaMasterUI`) + Consola CLI (`console.*`)
* **Persistencia:** JSON (`org.json` / `JsonDataStore`)
* **Testing:** JUnit 5
* **Documentación:** Diagramas UML, Diagramas de Secuencia y Javadocs incluidos en `/docs` y `/doc`.

---

## ⚙️ Cómo Ejecutar el Proyecto

1. Clona este repositorio:
   ```bash
   git clone [https://github.com/Juan-Baez9/BoletaMaster-Ticketing-System.git](https://github.com/Juan-Baez9/BoletaMaster-Ticketing-System.git)