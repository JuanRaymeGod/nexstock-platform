# Decisiones de arquitectura

## Estilo
Microservicios con un API Gateway como punto de entrada.

## Propiedad de datos
Cada servicio administra su propia base de datos lógica. No se permiten consultas directas a tablas de otro servicio ni claves foráneas entre bases.

## Comunicación inicial
REST síncrono para el MVP. La mensajería asíncrona (por ejemplo RabbitMQ) se evaluará cuando existan eventos y consumidores reales.

## Identificadores
UUID para recursos expuestos entre servicios.

## Inventario
El saldo se modifica mediante movimientos auditables y operaciones transaccionales.

## Seguridad
Auth Service emitirá tokens. El Gateway validará autenticación y autorización en una etapa posterior. Los servicios no deben confiar en datos de usuario enviados libremente por el cliente.
