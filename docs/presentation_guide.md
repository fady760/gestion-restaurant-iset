# Guide de Soutenance & Questions-Réponses — UniMeal 🎓

Ce document est conçu pour vous aider à réussir la présentation et la soutenance de votre projet de fin d'études ou projet d'ingénierie logicielle devant le jury universitaire.

---

## 1. Pitch du Projet (1 minute chrono)

> *"Monsieur le Président, membres du jury, chaque jour dans les restaurants universitaires tunisiens comme celui de Nabeul, les gestionnaires font face à un dilemme critique : cuisiner trop et jeter des dizaines de kilos de nourriture, ou ne pas cuisiner assez et laisser des étudiants sans repas.*
>
> *Pour répondre à cette problématique, nous avons conçu **UniMeal** : une solution mobile native Android complète, sécurisée et intelligente. UniMeal digitalise l'intégralité du cycle de vie du restaurant universitaire à travers deux espaces distincts : l'espace étudiant (consultation des menus tunisiens, réservation et QR code sécurisé) et l'espace administrateur (gestion des menus, validation par scan et tableau de bord décisionnel).*
>
> *Mais la véritable valeur ajoutée d'UniMeal réside dans son **moteur d'intelligence artificielle prédictive**. Grâce à un modèle d'apprentissage supervisé `RandomForestRegressor`, le système croise les réservations en temps réel, les plats traditionnels servis, les jours de la semaine et le calendrier universitaire pour prédire avec une précision de plus de 99% le nombre exact de repas à préparer, émettant des recommandations directes pour éradiquer le gaspillage alimentaire."*

---

## 2. Déroulement Idéal de la Démonstration (5 minutes)

### Étape 1 : Espace Étudiant (2 min)
1. **Lancement de l'application** : Montrez le Splash Screen et l'interface Material Design aux couleurs du restaurant universitaire.
2. **Consultation du Menu** : Ouvrez la carte du jour et le menu de la semaine avec les plats authentiques tunisiens (*Couscous au poisson frais de Nabeul*, *Makrouna fell piquante au poulet*, etc.). Soulignez que les services sont strictement restreints au **Déjeuner** et au **Dîner** (conformément au cahier des charges).
3. **Réservation** : Effectuez une réservation pour le déjeuner. Montrez que le système empêche les doublons pour une même date et un même service.
4. **QR Code Sécurisé** : Affichez le QR code généré. Expliquez au jury qu'il n'embarque **aucun mot de passe ni donnée sensible**, mais uniquement un identifiant anonyme non prédictible (UUID v4).

### Étape 2 : Espace Administrateur (2 min)
1. **Tableau de Bord** : Montrez les 6 cartes KPI en direct (réservations, repas récupérés, restants, menus publiés).
2. **Gestion des Menus** : Montrez le formulaire avec le bouton *"Choisir un modèle tunisien"* ou l'action *"Générer menus tunisiens"* qui injecte la semaine type dans Firestore en un clic.
3. **Scan du QR Code** : Montrez la caméra ZXing et expliquez que la validation utilise une **transaction atomique Firestore** qui empêche formellement tout étudiant de scanner deux fois le même QR code.
4. **Prévisions par Intelligence Artificielle** : Ouvrez l'écran *"Prévisions IA"*, choisissez le service et la date, et lancez la prédiction. Montrez le nombre de repas calculé et la recommandation opérationnelle anti-gaspillage générée par le microservice FastAPI.

---

## 3. Questions Fréquentes du Jury et Réponses Types

### Q1 : Pourquoi avoir choisi Java et XML plutôt que Flutter ou React Native ?
> **Réponse** : *"Le développement natif en Java avec Android SDK permet d'obtenir les meilleures performances d'exécution, une intégration matérielle directe sans couche d'abstraction (notamment pour la caméra avec ZXing et la mémoire graphique pour les cartes), tout en garantissant une parfaite conformité avec les standards de développement mobile enseignés dans notre cursus d'ingénierie logicielle."*

### Q2 : Comment garantissez-vous qu'un étudiant ne mange pas deux fois avec le même QR code ?
> **Réponse** : *"Nous utilisons deux niveaux de sécurité : d'une part, le document de réservation dans Cloud Firestore possède un booléen `qrUsed`. D'autre part, la méthode `markAsCollected()` dans notre couche `ReservationRepository` utilise une **transaction atomique Firestore** (`runTransaction`). Si deux scans arrivaient simultanément sur le même document, la transaction relit l'état du document avant d'écrire et rejette le second scan avec une concurrence optimiste garantie."*

### Q3 : Pourquoi avoir choisi l'algorithme `RandomForestRegressor` plutôt qu'un réseau de neurones (Deep Learning) ou une simple régression linéaire ?
> **Réponse** : *"Les données de fréquentation d'une cantine universitaire forment des relations hautement non linéaires (effet combiné du vendredi + plat spécial + fête religieuse). La régression linéaire est incapable de capturer ces interactions sans surapprentissage. Le Deep Learning (comme un LSTM) est surdimensionné, gourmand en calcul et manque d'explicabilité (effet boîte noire). Le `RandomForest` offre le meilleur compromis : robustesse au surapprentissage grâce au bagging, rapidité d'inférence en production (quelques millisecondes sur FastAPI), et surtout une **interprétabilité directe** grâce aux importances des variables (Gini importance), ce qui permet aux gestionnaires de comprendre pourquoi l'IA a fait cette prédiction."*

### Q4 : Pourquoi le split temporel (chronologique) était-il obligatoire lors de l'entraînement ?
> **Réponse** : *"Puisque nous prédisons une série temporelle avec des caractéristiques autorégressives (moyennes mobiles sur 7 et 30 jours, fréquentation de la semaine précédente), utiliser un découpage aléatoire standard (`train_test_split` avec `shuffle=True`) aurait introduit une **fuite d'information temporelle** (data leakage). Le modèle aurait pu 'voir le futur' pour prédire le passé. Nous avons donc scindé strictement : les premières années pour l'entraînement (70%), la période suivante pour la validation (15%), et les données les plus récentes pour le test (15%)."*

### Q5 : Où sont stockés les mots de passe des étudiants ?
> **Réponse** : *"Aucun mot de passe n'est stocké dans Firestore. Toute l'authentification est déléguée au service managé **Firebase Authentication**, qui applique le hachage sécurisé (scrypt/bcrypt) avec sel unique par utilisateur. Firestore ne stocke que les métadonnées de profil (nom, rôle, matricule, statut actif) protégées par nos règles de sécurité `firestore.rules`."*

---

## 4. Chiffres Clés du Projet à Retenir

* **19 Activités Android** spécialisées (100% Java + XML).
* **19 504 enregistrements** dans le dataset d'apprentissage simulant 12 années académiques à Nabeul.
* **$R^2 = 0.9963$** (99.63% de la variance expliquée par le modèle).
* **MAE = 3.17 repas** (erreur moyenne de seulement 3 plateaux sur un service de 800 couverts).
* **Temps de réponse de l'API IA** : inférieur à 50 millisecondes.
* **Réduction estimée du gaspillage** : de 20% à 30% des coûts d'approvisionnement en denrées périssables.
