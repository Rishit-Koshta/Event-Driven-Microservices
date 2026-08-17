# Event-Driven E-Commerce — Console

A React + Vite + Tailwind dashboard for demoing the microservices backend
(API Gateway, User/Order/Payment/Inventory/Notification services, Kafka,
Eureka, Config Server, Zipkin).

## Run it

```bash
npm install
npm run dev
```

Opens at `http://localhost:5173`. Make sure your backend stack (API Gateway
on `:8080`, Eureka on `:8761`, Config Server on `:8888`, Zipkin on `:9411`)
is running first — the app talks to the gateway only, never to individual
services directly.

## Pages

- **Dashboard** — order/user/inventory stat cards, recent orders, quick actions
- **Users** — `POST /users`, `GET /users/:id`
- **Inventory** — `POST /inventory`, `PUT /inventory/:productId`, `GET /inventory/:productId`
- **Orders** — `POST /orders` and an order list
- **Order Details** — per-order pipeline checklist (order → outbox → payment → inventory → notification)
- **Event Flow** — animated walkthrough of the Kafka pipeline with a simulated terminal log, for interviews/demos
- **Architecture** — static service topology + links to Eureka/Config Server/Zipkin

## Data source

Every table (Users, Inventory, Orders, Dashboard) now reads straight from
the live `GET /users`, `GET /inventory`, and `GET /orders` endpoints — no
client-side caching or localStorage. `OrderDetails.jsx` polls
`GET /orders/:id` every 2 seconds for a short window after you land on the
page, so the status badge and pipeline checklist flip from `CREATED` to
`COMPLETED`/`FAILED` as Kafka finishes processing.

## Design notes

Light "console" theme built from six brand colors: Deep Navy (`#29334F`)
anchors the sidebar and primary text, Dark Blue (`#354D7A`) is the primary
action color, Medium Blue (`#4569A5`) handles links and "healthy/active"
status, Soft Blue (`#8FAFC9`) is used for faint labels and muted icons,
Pale Aqua (`#C4E2E2`) tints borders and highlight fills, and Warm White
(`#F8F7F2`) is the page background. Two extra desaturated tones (a muted
gold and a muted terracotta) are used only for status badges — "pending /
low stock" and "failed / out of stock" — since the brand palette itself has
no warning/error color.

Typeface is **Avenir Next**, with a fallback stack (`Avenir`, then Inter,
then the system sans-serif) for machines that don't have it installed —
Avenir Next is a licensed Apple/Linotype font and isn't available to load
from Google Fonts, so it'll only render if it's already on the viewer's
machine (it ships with macOS/iOS). If you want it to look identical on any
machine, you'd need to self-host the font files (`.woff2`) yourself — happy
to wire that up if you have a license for them.

The Event Flow page is the centerpiece: an animated Kafka pipeline paired
with a navy terminal-style log panel — the best single screen for walking
an interviewer through the event-driven architecture without needing
terminal windows open.
