# 🎬 CineMax, MoviesApp ELKAMILI

![Android](https://img.shields.io/badge/Android-Java-3DDC84?style=flat&logo=android&logoColor=white) ![License](https://img.shields.io/badge/license-MIT-green.svg)

Application Android Native développée en Java + XML
Module : Systèmes Embarqués

## Fonctionnalités
- 100 films via API TMDB
- Recherche texte et vocale
- Filtres avancés (note, année, genre, Masquer les films +18)
- Film surprise par secousse du téléphone
- Détails film : casting, films similaires, trailer
- Favoris sauvegardés dans le cloud
- CineBot — chatbot IA spécialisé cinéma
- Google Maps — cinéma le plus proche
- Caméra — selfie + partage
- Dashboard 6 capteurs en temps réel
- NFC — partage de films physique
- Multilingue : Français / Anglais / Arabe

## Lancer le projet
1. Ouvrir le dossier dans Android Studio (JDK 17, Gradle fourni via `gradlew`).
2. Copier `local.properties.example` en `local.properties` (ignoré par git) et y mettre vos propres clés : `TMDB_API_KEY`, `OPENROUTER_API_KEY` (chatbot), `MAPS_API_KEY` (Google Maps). Sans clé, l'application compile mais les films, le chatbot et la carte ne fonctionnent pas. Ajoutez aussi votre propre `google-services.json` si vous utilisez Firebase.
3. Lancer sur un appareil réel pour tester les capteurs et le NFC (l'émulateur ne les simule pas tous).

## Structure
```
app/src/main/java/   activités et logique (Java)
app/src/main/res/    mises en page XML, ressources, traductions FR / EN / AR
VHDL/                exercices du module (hors application)
```

## Démo vidéo
[▶️ Voir la démo](https://drive.google.com/file/d/19IQc9v_ZfxVGtoR1q22UCvyTiDo5w8zm/view?usp=sharing)