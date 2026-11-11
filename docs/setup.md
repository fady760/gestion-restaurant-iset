# Guide d'Installation et de Déploiement — UniMeal

Ce guide pas à pas vous accompagne dans la mise en service complète de la solution UniMeal (Application Android + Microservice IA + Backend Firebase).

---

## 1. Prérequis Système

- **Système d'Exploitation** : Windows 10/11, macOS, ou Linux.
- **Java Development Kit** : JDK 17 (ex. Eclipse Temurin 17 ou OpenJDK 17).
- **IDE Recommandé** : Android Studio Hedgehog (2023.1.1) ou supérieur.
- **Python** : Version 3.10 ou supérieure avec `pip`.
- **Compte Google** : Pour l'accès à la console Firebase.

---

## 2. Configuration du Backend Firebase

1. Rendez-vous sur la [Console Firebase](https://console.firebase.google.com/) et créez un nouveau projet (ex: `unimeal-nabeul`).
2. Ajoutez une application Android :
   - Package name : `com.unimeal.nabeul` (obligatoire).
   - Téléchargez le fichier `google-services.json`.
   - Copiez `google-services.json` dans :
     ```
     UniMeal/android-app/app/google-services.json
     ```
3. Activez **Firebase Authentication** :
   - Onglet *Sign-in method* -> Activez **Adresse e-mail/Mot de passe**.
4. Activez **Cloud Firestore Database** :
   - Créez la base en mode production.
   - Région recommandée : `europe-west3` (Francfort) ou proche.
   - Déployez les règles de sécurité depuis `UniMeal/firebase/firestore.rules`.
   - Déployez les index composites depuis `UniMeal/firebase/firestore.indexes.json`.
5. Activez **Cloud Storage** :
   - Activez le bucket par défaut pour l'hébergement des photographies des plats.
6. Créez manuellement le compte administrateur racine (voir le guide dans le `README.md` principal).

---

## 3. Mise en Route du Microservice IA (FastAPI)

Dans un terminal dédié :

```bash
cd UniMeal/ai_model

# Créer un environnement virtuel isolé
python -m venv venv

# Activer l'environnement virtuel
# Sur Windows :
venv\Scripts\activate
# Sur Linux / macOS :
source venv/bin/activate

# Installer les librairies requises
pip install -r requirements.txt

# Générer le jeu de données d'apprentissage
python dataset/generate_dataset.py

# Entraîner et sauvegarder le modèle RandomForest
python train_model.py

# (Optionnel) Calculer les métriques et graphiques d'évaluation
python evaluate_model.py

# Démarrer le serveur HTTP Uvicorn
uvicorn main:app --host 0.0.0.0 --port 8000 --reload
```

Vérifiez le fonctionnement en accédant à `http://localhost:8000/health` ou `http://localhost:8000/docs`.

---

## 4. Compilation et Exécution de l'Application Android

1. Lancez **Android Studio**.
2. Sélectionnez **File > Open...** puis sélectionnez le répertoire `UniMeal/android-app`.
3. Laissez Android Studio télécharger les dépendances Gradle (Gradle Sync).
4. **Vérification de l'URL de l'API IA** :
   - Si vous testez sur un **émulateur officiel Android Studio** : l'URL configurée `http://10.0.2.2:8000/` est déjà prête.
   - Si vous testez sur un **smartphone physique relié en Wi-Fi** : ouvrez `android-app/app/build.gradle` et modifiez `AI_API_BASE_URL` avec l'adresse IP locale de votre ordinateur (ex. `http://192.168.1.50:8000/`).
5. Branchez un appareil Android ou lancez un émulateur (AVD Pixel recommandé, Android 11+).
6. Cliquez sur le bouton vert **Run 'app'** (`Shift + F10`).
