# Entrega de notificaciones

Las notificaciones están desactivadas por defecto.
Para habilitarlas, configurar APP_NOTIFICATIONS_ENABLED=true
y las credenciales de los proveedores correspondientes.

## Cómo se generan

Cuando el stock de un producto llega al umbral mínimo o queda por debajo, y no tiene una alerta abierta,
se crea una alerta y una notificación pendiente por cada canal activo. La alerta se resuelve al reponer el stock.

El canal de WhatsApp se crea solo si la cuenta tiene un teléfono. El número se copia al canal
cuando este se crea y no se actualiza automáticamente después.

## WhatsApp (Twilio)

Variables:

- `TWILIO_ACCOUNT_SID`
- `TWILIO_AUTH_TOKEN`
- `TWILIO_WHATSAPP_FROM`: número remitente de Twilio.
- `TWILIO_CONTENT_SID`: opcional, identificador de una plantilla.

Si `TWILIO_CONTENT_SID` está vacío, se envía el texto de la alerta. Si tiene un valor, se envía
esa plantilla en lugar del texto. No se envían variables de plantilla.

En las pruebas con Twilio Trial se usó una plantilla de ejemplo, fija y en inglés,
con un número habilitado en la cuenta de prueba. El mensaje recibido no muestra el aviso de stock bajo.

## Correo

`APP_NOTIFICATIONS_DELIVERY` admite `smtp` (valor por defecto) o `mailtrap-api`.
Con `mailtrap-api` se requieren `MAILTRAP_API_URL`, `MAILTRAP_API_TOKEN` y `MAIL_FROM`.

La recuperación de contraseña se configura aparte con `APP_PASSWORDRESET_DELIVERY`
(`log`, `smtp` o `mailtrap-api`).

## Antes de activar los envíos

Revisar las notificaciones pendientes de la base de datos: al activar los envíos,
el backend intenta enviarlas. Cada una tiene un máximo de 3 intentos.

## Alcance verificado

El envío de WhatsApp se probó en local a partir de un ajuste de inventario y de una venta
desde la aplicación Angular. Para la versión 1.2.0, el envío en Railway aún no se ha verificado.

## Posible reenvío

Si SMTP o Twilio acepta un mensaje y el proceso falla antes de
guardar el estado SENT, el mensaje puede volver a enviarse al
recuperarse para su procesamiento.

Por ello, no se garantiza una entrega exactamente una vez:
el destinatario podría recibir una notificación duplicada.

## Prueba sin SMTP

Ejecutar:

    .\mvnw.cmd "-Dtest=NotificationsDisabledContextTest" test

Estas pruebas verifican el arranque del contexto de notificaciones
sin JavaMailSender, con notificaciones desactivadas explícitamente
y con la propiedad de activación ausente.
No sustituyen una prueba de arranque completo del backend.
