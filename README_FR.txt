BUS NAKA — prototype Android (v0.1)

Ce projet est un point de départ Android Studio, pas encore un APK prêt à installer.

Inclus :
- Interface sombre BUS NAKA.
- Carte Google Maps en mode satellite centrée sur Antananarivo.
- Inclinaison/rotation de la carte pour une vue 3D.
- Demande d'autorisation GPS et affichage de la position du téléphone.
- Champ de destination et écran d'information.

IMPORTANT — configuration obligatoire :
1. Installer Android Studio sur un ordinateur.
2. Ouvrir le dossier BusNakaAndroid dans Android Studio.
3. Créer une clé Google Maps Platform et activer Maps SDK for Android.
4. Remplacer YOUR_GOOGLE_MAPS_API_KEY dans app/src/main/AndroidManifest.xml par la clé.
5. Synchroniser Gradle puis lancer sur un téléphone Android.

Limites honnêtes de cette première version :
- Les lignes, arrêts, tarifs et horaires taxi-be ne sont pas encore intégrés.
- Le bouton de recherche ne calcule donc pas encore un vrai trajet.
- Les bâtiments 3D dépendent de la couverture cartographique disponible dans la zone.
- Une connexion Internet est nécessaire pour les images satellite.

Étape suivante :
Collecter et vérifier les données réelles des lignes taxi-be d'Antananarivo
(lignes, terminus, arrêts, correspondances et tarifs), puis connecter un moteur
d'itinéraires. Ne pas publier de tarifs ou trajets non vérifiés.
