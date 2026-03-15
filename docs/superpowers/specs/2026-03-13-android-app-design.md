# EcooIA — App Android Nativa: Documento de Diseño

Fecha: 2026-03-13
Estado: Aprobado
Alcance: App Android con paridad total con la web

---

## 1. Contexto

EcooIA es un SaaS multi-tenant de gestión empresarial con IA. El backend (NestJS + PostgreSQL 16 + Redis 7 + BullMQ) expone ~80 endpoints REST, streaming SSE para chat, y WebSocket (Socket.IO) para eventos real-time.

La web (Next.js 16 + React 19) implementa todos los módulos: CORE Builder, Packs, Asistentes de Chat, Agentes Autónomos, Workflows, Aprobaciones, Tools, CRM e Admin.

Este documento define la arquitectura, stack y diseño de la app Android nativa con paridad total con la web, todos los roles desde el inicio.

## 2. Mapeo de roles API → UI

El backend define 5 roles: `super_admin`, `admin`, `editor`, `viewer`, `external_consultant`. Cada usuario tiene `assigned_modules` que filtra qué módulos puede ver. La app usa los roles del API directamente.

| Rol API | Persona UX | Qué puede hacer en la app |
|---|---|---|
| `super_admin` | Administrador principal | Todo. Configurar org, usuarios, agentes, workflows, integraciones, monitoring. Cambiar entre organizaciones. |
| `admin` | Administrador | Todo excepto switch-org. Gestionar CORE, packs, agentes, workflows, tools, CRM, usuarios. |
| `editor` | Operador / Editor | Usar asistentes de chat, editar secciones del CORE, ver agentes y workflows. No puede crear/eliminar agentes ni cambiar configuración de org. |
| `viewer` | Visor / Supervisor | Solo lectura. Ver dashboards, monitorear agentes, ver ejecuciones, aprobar/rechazar acciones en la cola de aprobaciones. Chat con asistentes. |
| `external_consultant` | Consultor externo | Acceso limitado por `assigned_modules`. Puede tener acceso a CORE y packs de múltiples organizaciones. Switch-org habilitado. |

La navegación (bottom bar y pantallas disponibles) se construye dinámicamente combinando `role` + `assigned_modules`. El campo `role` en `UserEntity` almacena el código del API (`super_admin`, `admin`, etc.).

## 3. Decisiones de stack

| Categoría | Elección | Qué hace |
|---|---|---|
| UI | Jetpack Compose + Material3 | Construir las pantallas |
| Navegación | Compose Navigation (type-safe) | Moverse entre pantallas |
| Inyección de dependencias | Hilt | Conectar automáticamente las piezas de la app |
| REST | Retrofit + OkHttp | Llamadas HTTP al backend (~65 endpoints) |
| WebSocket | Socket.IO Android Client | Conexión persistente para datos en tiempo real (9 canales) |
| Serialización | kotlinx.serialization | Convertir JSON a objetos Kotlin |
| Async | Coroutines + Flow | Operaciones asíncronas y streaming |
| Base de datos local | Room | Cache offline |
| Preferencias | DataStore + EncryptedSharedPreferences | Configuraciones y tokens seguros |
| Imágenes | Coil | Cargar imágenes eficientemente |
| Estructura | Multi-module por feature | Separación en módulos Gradle independientes |
| Testing | JUnit5 + Turbine + MockK | Pruebas automatizadas |

Decisiones transversales:

| Decisión | Elección |
|---|---|
| Offline | Cache inteligente (lectura offline, escritura requiere conexión) |
| Dark mode | Sí, desde el inicio |
| Push notifications | FCM (Firebase Cloud Messaging) |
| Biometría | Sí (BiometricPrompt) |
| Idioma | Solo español |

## 3. Comunicación: REST vs WebSocket

Documento detallado en: `ecooia/docs/current/ANDROID-WEBSOCKET-VS-REST-ANALYSIS.md`

### Resumen

- **REST (~65 endpoints)**: Auth, CRUD de organizaciones/cores/packs/asistentes/agentes/workflows/tools/CRM, triggers de jobs, acciones puntuales (aprobar, rechazar, kill).
- **WebSocket (9 canales)**: Chat streaming (reemplaza SSE), progreso de generación CORE, progreso de scraping, entrevista smart, progreso de packs, ejecución de agentes, ejecución de workflows, dashboard métricas, notificaciones push.

**Patrón**: REST dispara acciones → WebSocket reporta progreso y resultados.

**Nota sobre chat**: El backend actualmente usa SSE para streaming de chat. La decisión de mover chat a WebSocket requiere modificación del backend. Si el backend no está listo para WebSocket chat al momento de implementar, la app usará OkHttp EventSource como SSE client temporal, con la misma interfaz de Repository (`Flow<ChatToken>`) para que el cambio a WebSocket sea transparente para las capas superiores.

### Canales WebSocket

**Nota**: Los nombres de canales y eventos listados abajo son propuestos. Deben alinearse con los rooms y eventos definidos en el backend (Socket.IO Section 18 de la API spec: `org:{org_id}`, `agent:{agent_id}`, `execution:{execution_id}`, etc.) antes de implementar.

| Canal | Reemplaza/Complementa |
|---|---|
| `chat:{conversation_id}` | SSE `/chat/messages` |
| `core:generate:{job_id}` | Polling de jobs |
| `core:scrape:{job_id}` | `GET /scrape/:job_id` (polling) |
| `core:interview:{session_id}` | `POST smart/interview` + `answer` |
| `pack:generate:{job_id}` | Polling de jobs |
| `agent:execution` | Ya existe, se expande |
| `workflow:progress` | Ya existe, se expande |
| `dashboard:metrics` | Ya existe |
| `notification:push` | Ya existe |

## 4. Arquitectura: MVVM + Clean Architecture

### Estructura de módulos (16 módulos Gradle)

```
:app                      — MainActivity, NavHost, Hilt setup
:core:network             — Retrofit, Socket.IO, interceptors, auth
:core:database            — Room, DAOs, entities
:core:ui                  — Theme, componentes compartidos, design system
:core:common              — Modelos compartidos, utils

:feature:auth             — Login, registro, verificación, biometría
:feature:dashboard        — Dashboard home, notificaciones
:feature:core-builder     — Editor CORE, scraping, entrevista, versiones
:feature:packs            — Lista, detalle, progreso de generación
:feature:chat             — Asistentes, conversaciones, chat streaming
:feature:agents           — Lista, detalle, wizard de creación, ejecuciones
:feature:workflows        — Lista, detalle, editor canvas, ejecuciones
:feature:approvals        — Cola de aprobaciones, detalle, aprobar/rechazar
:feature:tools            — Catálogo, detalle, crear/editar
:feature:crm              — Pipelines, integraciones
:feature:admin            — Org settings, usuarios, monitoring, profile
```

### Capas internas por feature (paquetes)

Cada `:feature:*` tiene 3 paquetes internos:

```
:feature:agents/
  ├── ui/           — Screens (Compose), ViewModels
  ├── domain/       — UseCases, Models de dominio
  └── data/         — Repository, DTOs, mappers
```

### Flujo de datos

```
Screen (Compose)
  │ observa StateFlow
  ▼
ViewModel
  │ llama
  ▼
UseCase (lógica de negocio)
  │ llama
  ▼
Repository
  │ decide fuente
  ├─ Retrofit (API REST)     → guarda en Room → retorna Flow
  ├─ Socket.IO (WebSocket)   → actualiza Room → retorna Flow
  └─ Room (cache local)      → retorna Flow directo
```

**Single source of truth**: La UI siempre lee de Room. La API solo escribe en Room.

### Flujo de operación REST (ej: listar agentes)

1. Screen observa el estado del ViewModel via `StateFlow`
2. ViewModel llama al UseCase `GetAgentsUseCase`
3. UseCase llama al Repository `AgentRepository`
4. Repository decide: ¿hay cache en Room y hay conexión?
   - Con conexión → llama a Retrofit, guarda en Room, retorna
   - Sin conexión → retorna lo que hay en Room
5. Los datos suben como `Flow<List<Agent>>` hasta la Screen

### Flujo de operación WebSocket (ej: chat streaming)

1. Screen muestra mensajes y campo de input
2. ViewModel llama a `SendMessageUseCase`
3. UseCase llama a `ChatRepository`
4. Repository emite el mensaje por Socket.IO (`chat:send_message`)
5. Socket.IO recibe tokens (`chat:token`) → Repository los emite como `Flow<ChatToken>`
6. ViewModel acumula los tokens en el estado
7. Screen renderiza el texto creciendo token por token

## 5. Navegación y estructura de pantallas

### Bottom Navigation Bar (5 tabs)

| Tab | Icono | Módulos |
|---|---|---|
| Inicio | Home | dashboard |
| CORE | Book | core-builder, packs |
| Chat | Chat | assistants, chat |
| Agentes | Bot | agents, workflows, approvals |
| Más | Menu | admin, tools, crm |

Cada tab tiene su propio NavGraph anidado (back stack independiente). Cambiar de tab no pierde el estado. La navegación se construye dinámicamente según `assigned_modules` del usuario.

### Mapa de pantallas (~35 pantallas)

#### Auth (sin bottom bar)
- Login
- Register
- Verify Code
- Forgot Password
- Biometric Unlock

#### Dashboard
- Dashboard Home (stat cards, activity feed, quick actions)
- Notifications List

#### CORE & Packs
- Cores List
- Core Detail (secciones A-T con drawer lateral)
- Section Editor (rich text + chat IA en bottom sheet)
- Scraping Progress
- Interview (chat con IA)
- Versions
- Impact Analysis (bottom sheet de propagación)
- Packs List
- Pack Detail
- Pack Generation Progress

#### Chat
- Assistants List
- Conversations List (por asistente)
- Chat Screen (streaming, burbujas, acciones)

#### Agentes
- Agents List (filtro por estado en tabs)
- Agent Detail (timeline, métricas, controles)
- Agent Create Wizard (5 pasos)
- Executions List
- Execution Detail
- Workflows List
- Workflow Detail
- Workflow Editor (canvas con nodos)
- Workflow Execution Detail
- Approvals List
- Approval Detail (preview acción, aprobar/rechazar)

#### Más
- Organization Settings
- Users Management
- User Invite
- Tools List
- Tool Detail
- CRM Pipelines
- Integrations List
- Integration Setup (WhatsApp, Email, Webhook)
- Monitoring (tokens, logs, alertas, health)
- Profile / Logout

### Workflow Editor en móvil

- Canvas con zoom (pinch) y pan (drag)
- Nodos simplificados, tap → bottom sheet con propiedades
- Tap largo → drag para mover
- Conectar nodos: tap en puerto de salida → tap en puerto de entrada
- Formulario Guiado (wizard lineal) como alternativa por defecto en móvil

## 6. Design System Android

### Colores — Material3 ColorScheme

| Material3 | Light | Dark | Uso |
|---|---|---|---|
| `primary` | #1A5276 | #4A9BD9 | Botones principales, top bar, selección |
| `secondary` | #7B2D8E | #B06CC5 | Acento IA, badges de generación |
| `error` | #DC3545 | #FF6B7A | Errores, kill switch, riesgo alto |
| `surface` | #FFFFFF | #1A1A2E | Fondo de cards, modales |
| `background` | #F8F9FA | #121220 | Fondo general |
| `onPrimary` | #FFFFFF | #FFFFFF | Texto sobre primary |
| `tertiary` | #28A745 | #5DD97E | Agente activo, aprobado, éxito |

Colores semánticos custom:

| Token | Light | Dark | Uso |
|---|---|---|---|
| `warning` | #FFC107 | #FFD54F | Agente pausado, progreso, desactualizado |
| `riskLow` | #28A745 | #5DD97E | Badge riesgo bajo |
| `riskMedium` | #FFC107 | #FFD54F | Badge riesgo medio |
| `riskHigh` | #DC3545 | #FF6B7A | Badge riesgo alto |
| `riskCritical` | #8B0000 | #FF4444 | Badge riesgo crítico |

### Tipografía

| Fuente | Uso |
|---|---|
| Inter | Todo el texto general (títulos, cuerpo, labels) |
| JetBrains Mono | IDs, logs, JSON, código, tokens consumidos |

### Spacing

Múltiplos de 4dp: 4dp (mínimo), 8dp (elementos relacionados), 16dp (padding cards), 24dp (padding pantalla), 32dp (separación secciones).

### Componentes compartidos (:core:ui)

| Componente | Uso |
|---|---|
| `EcooiaTopBar` | Top bar con título, back, acciones |
| `EcooiaCard` | Card con borde, sombra, click |
| `EcooiaStatCard` | Card de métrica (icono, valor, tendencia) |
| `EcooiaButton` | Primary, secondary, danger con 3 tamaños |
| `EcooiaTextField` | Input con label, error, validación |
| `EcooiaStatusBadge` | Badge de estado (active/paused/error) con dot animado |
| `EcooiaRiskBadge` | Badge de riesgo (low/medium/high/critical) |
| `EcoiaChatBubble` | Burbuja de chat (usuario/asistente) |
| `EcooiaProgressBar` | Barra de progreso para jobs |
| `EcooiaEmptyState` | Estado vacío con ilustración + CTA |
| `EcooiaLoadingState` | Skeleton loading |
| `EcooiaErrorState` | Error con retry |
| `EcooiaBottomSheet` | Bottom sheet para propiedades, filtros |
| `EcooiaConfirmDialog` | Diálogo de confirmación |

### Animaciones

| Situación | Animación |
|---|---|
| Transición entre pantallas | Slide horizontal (300ms) |
| Apertura de bottom sheet | Slide up (250ms) |
| Badge de agente activo | Pulse en el dot verde (loop) |
| Chat token streaming | Texto aparece progresivamente |
| Aprobación exitosa | Fila desliza a la derecha + fade out |
| Job completado | Checkmark animado |

## 7. Modelo de datos local (Room)

### Entidades

| Entidad | Campos principales | TTL cache |
|---|---|---|
| `UserEntity` | id, email, name, role, org_id, assigned_modules, avatar_url | 24h |
| `OrganizationEntity` | id, name, plan, settings | 24h |
| `CoreEntity` | id, name, status, completeness, version, updated_at | 1h |
| `CoreSectionEntity` | id, core_id, letter, title, content, confidence, status | 1h |
| `PackEntity` | id, core_id, name, type, status, content_preview, updated_at | 1h |
| `AssistantEntity` | id, name, description, pack_id, status, avatar_url | 1h |
| `ConversationEntity` | id, assistant_id, title, last_message_preview, updated_at | 1h |
| `MessageEntity` | id, conversation_id, role, content, created_at | Sin expiración |
| `AgentEntity` | id, name, template, status, autonomy, tools, success_rate, actions_hour | 5min |
| `AgentExecutionEntity` | id, agent_id, status, trigger, steps_json, started_at, finished_at, tokens | 5min |
| `WorkflowEntity` | id, name, status, nodes_json, trigger, updated_at | 5min |
| `ApprovalEntity` | id, agent_id, action_summary, risk, status, created_at | 2min |
| `ToolEntity` | id, name, description, category, risk_level | 1h |
| `NotificationEntity` | id, type, title, message, read, created_at | 12h |

### Estrategia de sincronización

- **Con conexión**: Fetch API → guardar en Room → UI observa Room (Flow)
- **Sin conexión**: UI observa Room directamente (datos del último fetch)
- **Pull-to-refresh**: Fetch fresh ignorando cache
- **Evento WebSocket**: Actualizar entidad en Room → UI se actualiza automáticamente
- **Cache expirado sin conexión**: Muestra dato expirado con banner "Última actualización: hace X"

## 8. Seguridad

### Almacenamiento de tokens

| Dato | Dónde | Cifrado |
|---|---|---|
| `access_token` | EncryptedSharedPreferences | AES256, clave en Android Keystore |
| `refresh_token` | EncryptedSharedPreferences | AES256, clave en Android Keystore |
| Preferencias | DataStore | Sin cifrar (no sensible) |
| Cache | Room | Sin cifrar (datos ya vistos por el usuario) |

### Flujo de autenticación

```
App abre
  │
  ├─ ¿Hay tokens guardados?
  │   ├─ NO → Login
  │   └─ SÍ → ¿Biometría habilitada?
  │       ├─ SÍ → BiometricPrompt → descifra tokens → valida con /auth/me
  │       └─ NO → Valida access_token con /auth/me
  │           ├─ 200 → Dashboard
  │           ├─ 401 → Intenta refresh → OK: Dashboard / Falla: Login
  │           └─ Sin conexión → Entra con cache (modo offline)
```

### Interceptor de autenticación (OkHttp)

- Inyecta `Authorization: Bearer {access_token}` en cada request
- 401 → Lock para evitar refreshes simultáneos → `POST /auth/refresh` → reintentar request original
- Si refresh falla → evento global `SessionExpired` → navega a Login
- 429 → Lee `Retry-After` → reintenta después

### Socket.IO auth

- Token en `auth` del handshake
- Si desconecta por token expirado → refresca → reconecta automáticamente

### Protecciones adicionales

| Protección | Implementación |
|---|---|
| Certificate pinning | OkHttp `CertificatePinner` contra `app.ecooia.com` |
| No backup | `android:allowBackup="false"` |
| Screenshot prevention | `FLAG_SECURE` en pantallas sensibles |
| ProGuard/R8 | Ofuscación en release builds |
| Timeout de sesión | Background >30min → pedir biometría al volver |
| Root detection | Aviso (no bloqueo) si dispositivo tiene root |

## 9. Manejo de errores y estados de UI

### Estados de cada pantalla

| Estado | UI | Cuándo |
|---|---|---|
| Loading | Skeleton shimmer | Primer fetch, sin cache |
| Content | Datos renderizados | Fetch exitoso o cache disponible |
| Empty | Ilustración + texto + CTA | Fetch exitoso sin datos |
| Error | Mensaje + botón reintentar | Fetch falló y no hay cache |

### Errores HTTP

| Código | Comportamiento |
|---|---|
| 401 | Refresh silencioso. Si falla → Login con "Sesión expirada" |
| 403 | Snackbar: "No tenés permisos para esta acción" |
| 404 | Snackbar: "El recurso no existe o fue eliminado". Navegar atrás. Relevante cuando el usuario toca una push notification de algo que ya se eliminó. |
| 422 | Errores mapeados a campos del formulario |
| 429 | Snackbar con tiempo de espera. Botón deshabilitado temporalmente |
| 5xx | Snackbar con retry |
| Sin conexión | Cache + banner offline, o Error si no hay cache |

### Errores WebSocket

| Situación | Comportamiento |
|---|---|
| Desconexión | Reconexión automática (backoff exponencial). Badge "Reconectando..." |
| Reconexión exitosa | Badge desaparece. Re-fetch de datos que pudieron cambiar |
| Fallo permanente (>30s) | Banner: "Conexión en tiempo real perdida". Pull-to-refresh disponible |

### Feedback por acción

| Acción | Feedback |
|---|---|
| Guardar sección CORE | Texto "Guardado" en toolbar |
| Aprobar acción | Fila anima saliendo + Snackbar "Aprobado" |
| Rechazar acción | Modal se cierra + Snackbar "Rechazado" |
| Kill switch | Dialog confirmación → Badge rojo + Snackbar "Agente detenido" |
| Enviar mensaje chat | Burbuja inmediata (optimistic UI), icono error con retry si falla |
| Generar pack | Pantalla de progreso con barra real-time |
| Error formulario | Campos en rojo con mensaje inline |

## 10. Testing

### Estrategia por capa

| Capa | Qué se testea | Herramienta | Cobertura |
|---|---|---|---|
| domain/ (UseCases) | Lógica de negocio, transformaciones, reglas | JUnit5 + MockK | Alta |
| data/ (Repositories) | Llamadas API, cache en Room, manejo de errores | JUnit5 + MockK + Turbine | Alta |
| data/ (Room DAOs) | Queries SQL | JUnit5 + Room in-memory DB | Media |
| ui/ (ViewModels) | Transiciones de estado | JUnit5 + MockK + Turbine | Media |
| ui/ (Screens) | Renderizado y interacciones | Compose UI Test | Baja (solo críticas) |
| Integración | Flujos completos | Compose UI Test + MockWebServer | Baja (happy paths) |

### Qué NO se testea

- Compose UI de pantallas simples (listas, detalle)
- Llamadas Retrofit directas (solo en integración)
- Room entities (data classes sin lógica)

## 11. Deep linking

### Esquema

- **App Links** (verificados): `https://app.ecooia.com/m/...` (requiere `assetlinks.json` en el servidor)
- **URI scheme** (fallback): `ecooia://...`

### Rutas

| URI | Pantalla |
|---|---|
| `.../agents/{id}` | Agent Detail |
| `.../approvals/{id}` | Approval Detail |
| `.../chat/{conversation_id}` | Chat Screen |
| `.../core/{core_id}` | Core Detail |
| `.../workflows/{id}` | Workflow Detail |
| `.../notifications` | Notifications List |

### Flujo con autenticación

Si el usuario no está autenticado al recibir un deep link, se guarda el URI de destino, se muestra login/biometría, y al autenticarse se navega al destino original.

### Push notifications → deep link

Cada notificación FCM incluye un campo `data.deep_link` con el URI. Al tocar la notificación, la app navega al destino. Si el recurso ya no existe (404), muestra Snackbar y navega al dashboard.

## 12. Process death y estado transitorio

### Problema

Android puede matar el proceso de la app en background. Al volver, los ViewModels se recrean y todo el estado en memoria se pierde.

### Estrategia

| Tipo de estado | Solución |
|---|---|
| Datos de lista/detalle | Room (single source of truth). Se recuperan automáticamente. |
| Formularios en progreso (Agent Create Wizard, Register) | `SavedStateHandle` en el ViewModel. Los campos del formulario se persisten automáticamente. |
| Workflow Editor (posición de nodos, canvas) | Guardar estado en Room como borrador (`nodes_json` con posiciones). Auto-save cada cambio. |
| Section Editor (texto en edición) | Auto-save en Room cada 30 segundos (ya definido). |
| Posición de scroll en listas | Compose `LazyListState` se preserva con `rememberSaveable`. |
| Paso actual de wizards | `SavedStateHandle` guarda el índice del paso actual. |

## 13. Paginación

### Estrategia por tipo de dato

| Datos | Tipo de paginación | Implementación |
|---|---|---|
| Mensajes de chat | Cursor (scroll infinito hacia arriba) | Paging 3 + Room `RemoteMediator`. Carga páginas de 50 mensajes. |
| Ejecuciones de agentes | Offset (lista con load more) | Paging 3 + Room `RemoteMediator`. Páginas de 20. |
| Logs de monitoring | Offset (lista con load more) | Paging 3 sin Room (no se cachean logs). Páginas de 50. |
| Notificaciones | Offset | Paging 3 + Room `RemoteMediator`. Páginas de 20. |
| Listas cortas (agentes, workflows, packs, tools) | Sin paginación | Fetch completo. Raro que superen 100 items por organización. |

### Almacenamiento local con paginación

Para `MessageEntity`, se guarda un máximo de 500 mensajes por conversación en Room. Los más antiguos se eliminan al insertar nuevos. El usuario puede cargar más haciendo scroll hacia arriba (fetch de la API).

## 14. Archivos y adjuntos

### Flujo de envío de archivo en chat

1. Usuario toca botón clip → file picker del sistema (documentos) o cámara
2. Si es imagen, se comprime a máximo 1920px de lado mayor y 80% de calidad JPEG
3. Se muestra preview en la burbuja con barra de progreso
4. `POST /files/upload` (multipart) con progress tracking via OkHttp
5. Al completar, se envía el mensaje con referencia al archivo subido

### Restricciones

| Restricción | Valor |
|---|---|
| Tamaño máximo por archivo | 10MB |
| Tipos permitidos | PDF, DOCX, XLSX, JPG, PNG, TXT |
| Archivos por mensaje | 1 |

### Cache local de archivos

Los archivos descargados se guardan en el cache interno de la app (`context.cacheDir`). Se limpian automáticamente cuando el espacio es bajo (Android lo maneja). No se guardan en almacenamiento externo.

## 15. Accesibilidad

| Requisito | Implementación |
|---|---|
| Content descriptions | Todas las imágenes e íconos con `contentDescription` descriptivo para TalkBack |
| Touch targets | Mínimo 48dp x 48dp en todos los elementos interactivos |
| Contraste de colores | Ratio mínimo 4.5:1 para texto normal, 3:1 para texto grande (validar colores custom) |
| Focus order | Orden lógico de lectura en cada pantalla con `Modifier.semantics` |
| Live regions | Chat streaming y badges de estado con `LiveRegionMode.Polite` para anunciar cambios |
| Escalado de texto | Soporte de font scale del sistema (no usar `sp` fijo para contenedores) |

## 16. Build, release y CI/CD

### Build variants

| Variant | API base URL | Certificate pin | Logs |
|---|---|---|---|
| `debug` | `http://10.0.2.2:4000/api/v1` (emulador) / `http://localhost:4000/api/v1` | No | Sí (Logcat) |
| `staging` | `https://staging.ecooia.com/api/v1` | Sí | Sí |
| `release` | `https://app.ecooia.com/api/v1` | Sí | No |

### Configuración

- `BuildConfig` fields para API URL, Socket.IO URL, FCM sender ID por variant
- ProGuard/R8 activado solo en `release`
- `debuggable = false` en `release`

### Signing

- Debug: keystore automático de Android Studio
- Release: keystore seguro (no en el repo). Enrollment en Play App Signing para delegación de firma a Google.

### Versionamiento

- `versionCode`: incremental (1, 2, 3...)
- `versionName`: semántico `MAJOR.MINOR.PATCH` (1.0.0, 1.1.0, etc.)
- Definidos en `app/build.gradle.kts`

### CI/CD (futuro)

- GitHub Actions o similar
- En PR: lint + unit tests + build debug
- En merge a main: build release + upload a Play Console (internal testing track)

## 17. Monitoreo de conectividad

### Implementación

- `ConnectivityManager.NetworkCallback` en `:core:network`
- Expuesto como `StateFlow<NetworkStatus>` (enum: `Online`, `Offline`)
- Inyectado via Hilt como singleton
- Los Repositories lo consultan para decidir fuente de datos
- La UI lo observa para mostrar banners offline

### Acciones de escritura sin conexión

Cuando el usuario intenta una acción de escritura (aprobar, enviar mensaje, etc.) sin conexión:
- El botón se muestra habilitado
- Al tocar, se muestra Snackbar: "Sin conexión. Intentá cuando vuelvas a estar en línea."
- No se encola la acción (decisión de diseño: las acciones de agentes son tiempo-sensibles, aprobar offline no tiene sentido si el agente necesita ejecutar en el servidor)

## 18. FCM (Push Notifications)

### Registro del token FCM

1. Al hacer login exitoso → obtener FCM token via `FirebaseMessaging.getInstance().token`
2. Enviar token al backend: `POST /devices/register { fcm_token, platform: "android", device_name }`
3. Al hacer logout → `POST /devices/unregister { fcm_token }`
4. Si el token FCM se refresca (`onNewToken`) → re-registrar con el backend

**Nota**: El endpoint `POST /devices/register` no existe actualmente en la API spec. Requiere implementación en el backend.

### Formato de notificación

El backend envía notificaciones FCM con:
```
{
  "notification": { "title": "...", "body": "..." },
  "data": { "type": "approval|agent_error|budget_alert|...", "deep_link": "ecooia://approvals/uuid" }
}
```

### Canales de notificación Android (O+)

| Canal | Importancia | Sonido | Ejemplos |
|---|---|---|---|
| `approvals` | Alta | Sí | Nuevas aprobaciones pendientes |
| `agent_alerts` | Alta | Sí | Agente en error, presupuesto excedido |
| `general` | Default | Sí | Pack generado, CORE actualizado |

## 19. Notas sobre serialización

La API usa campos en `snake_case`. kotlinx.serialization requiere configuración explícita:

- Configurar `Json { namingStrategy = JsonNamingStrategy.SnakeCase }` (kotlinx.serialization 1.6+)
- Usar `kotlinx-serialization-converter` para integración con Retrofit
- Todos los DTOs en `data/` usan `@Serializable` de kotlinx

## 20. Referencias

- Análisis WebSocket vs REST: `ecooia/docs/current/ANDROID-WEBSOCKET-VS-REST-ANALYSIS.md`
- Visión de producto: `ecooia/docs/current/01-product-vision.md`
- API Specification: `ecooia/docs/current/06-api-specification.md`
- UX/UI Specification: `ecooia/docs/current/08-ux-ui-specification.md`
- Arquitectura backend: `ecooia/docs/current/04-architecture-document.md`
