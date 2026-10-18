# IFixPedia project structure

This document records the planned source layout and the feature ownership described in the project report. Source placeholders are intentionally empty; implementation is not included yet.

## Shared application foundation

- `navigation/`: app navigation graph and route organization.
- `core/ui/`: shared theme and reusable UI components.
- `data/`: shared models, repositories, and future local/remote data sources.
- `feature/onboarding/` and `feature/auth/`: welcome, role selection, login, registration, and session entry points.

## Feature areas

- `feature/client/`: client home, repair request and estimate, technician map/search and profile, booking, negotiation chat, service tracking, history, review, and profile.
- `feature/technician/`: partner registration, technician home, incoming orders, active service lifecycle, and technician profile.
- `feature/admin/`: dashboard, technician verification, profile-change approval, service monitoring, and reports/moderation.

## Four-person feature ownership from the report

1. **Daffi Ramadian — Estimate**: repair/device request data and LLM-based service cost estimate. Main area: `feature/client/estimate/`; shared estimate models/repository interfaces belong under `data/`.
2. **Hassan Nashrallah — Technician information and reputation**: technician profile, specialization, rating, and reviews. Main areas: `feature/client/technician_profile/` and `feature/client/review/`; shared technician/review models under `data/model/`.
3. **Muhammad Roofiif Ghozi — Location search**: technician service coordinates, map search, nearby results, and map selection. Main area: `feature/client/location/`; technician service-location setup belongs in `feature/technician/registration/`.
4. **Claresta Rahma El Riyanto — Booking and price negotiation**: bookings, chat messages, offers, final-price approval, and coordination. Main areas: `feature/client/booking/`, `feature/client/chat/`, and `feature/technician/orders/`.

Onboarding/auth, shared navigation, data contracts, and role-specific shells are cross-cutting work and should be agreed on by the team before parallel implementation. Admin workflows are included because the report specifies them, though no separate owner is assigned in its member split.

## Source of feature scope

The project report describes Guest, Client, Technician, and Admin roles. The Figma page `FULL IFIXPEDIA DESIGN` is organized into 13 sections: onboarding; login/registration; client home and service request; map and technician discovery; client booking/coordination; service progress and client profile; technician registration/verification; technician home/orders; active service/technician profile; admin home; admin verification/approval; admin monitoring/moderation; and a shared design system.

The PDF uses two different initial map search defaults: its use-case summary says 1 km and then five nearest technicians when empty, while the detailed location flow says 5 km and offers expansion to 10/15/20/25 km. Resolve this product-rule conflict before implementing map defaults.

Payments are described as direct between client and technician, outside the app. The structure therefore does not add an in-app payments feature.
