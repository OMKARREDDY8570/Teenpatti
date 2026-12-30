# Architecture

The project separates domain rules from Android presentation. Game rules and card models must remain free of Android and Compose dependencies. UI observes immutable state and sends typed actions to a game controller. AI controllers receive only their own hand plus public state. Local persistence is planned behind repository interfaces; no network dependency is permitted for offline play.
