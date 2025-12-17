### Nom: René Iraguha

# TP2-Application Hautlesbas
Plateforme de vente en ligne de chaussettes 

##  Description

Backend Java développé avec Maven pour la gestion d'un catalogue de chaussettes et de ventes en ligne. 

## Qu'est-ce que Maven ?

Maven est un outil de gestion et d'automatisation de construction de projets Java.

**Commandes Maven essentielles :**
#### Nettoyer le projet
- mvn clean          
#### Compile le code source
- mvn compile        
#### Exécute les tests
- mvn test           
     
#### Exécute la classe principale
- mvn exec:java -Dexec.mainClass="presentation.App"



## ️ Prérequis

- *JDK 24*
- *Maven*
- *Git*

##  Installation
### 1. Se placer dans le répertoire du projet
cd Hautlesbas

### Compiler avec Maven
mvn compile
### Executer avec Maven
mvn exec:java -Dexec.mainClass="presentation.App"

Le serveur démarré sur le port 1400
- http://localhost:1400/chaussettes
- http://localhost:1400/ventes


- Diagrammes de séquences

## Utilisations 
### API Chaussettes

#### 1. Lister toutes les chaussettes
**Description** : Récupère la liste complète des chaussettes disponibles en inventaire.

- **Type de requête** : `GET`
- **Chemin** : `/chaussettes`
- **Corps de requête** : Aucun
- **Code retour attendu** : `200 OK`

**Réponse attendue** :
```json
[
  {
    "identifiant": 1,
    "couleur": "rose",
    "taille": "medium",
    "typeTissu": "coton",
    "prix": 7.0
  },
  {
    "identifiant": 2,
    "couleur": "bleu",
    "taille": "large",
    "typeTissu": "laine",
    "prix": 10.0
  }
]
```

#### 2. Ajouter une paire de chaussettes à l'inventaire

**Type de requête** : `POST`  
**Chemin** : `/chaussettes`  
**Corps de requête** :
```json
{
  "couleur": "rose",
  "taille": "medium",
  "typeTissu": "coton",
  "prix": 7.0
}
```
**Code retour attendu** : `201 Created`  
**Réponse attendue** :
```json
{
  "identifiant": 1,
  "couleur": "rose",
  "taille": "medium",
  "typeTissu": "coton",
  "prix": 7.0
}
```
#### 3. Modifier une chaussette du catalogue

**Type de requête** : `PUT`  
**Chemin** : `/chaussettes/1`  
**Corps de requête** :
```json
{
  "couleur": "rouge",
  "taille": "large",
  "typeTissu": "laine",
  "prix": 8.5
}
```
#### 4. Supprimer une paire de chaussettes
**Description** : Retire une chaussette de l'inventaire.

- **Type de requête** : `DELETE`
- **Chemin** : `/chaussettes/{id}`
- **Corps de requête** : Aucun
- **Code retour attendu** : `204 No Content`

**Exemple** : `DELETE /chaussettes/5`

**Réponse attendue** : Aucun contenu (204)

#### 5. Rechercher des chaussettes par couleur

**Type de requête** : `GET`  
**Chemin** : `/chaussettes?couleur=rose`  
**Corps de requête** : Aucun

**Code retour attendu** : `200 OK`  
**Réponse attendue** :
```json
[
  {
    "identifiant": 1,
    "couleur": "rose",
    "taille": "medium",
    "typeTissu": "coton",
    "prix": 7.0
  }
]
```

#### 6. Rechercher des chaussettes par taille

**Type de requête** : `GET`  
**Chemin** : `/chaussettes?taille=medium`  
**Corps de requête** : Aucun

**Code retour attendu** : `200 OK`  
**Réponse attendue** :
```json
[
  {
    "identifiant": 1,
    "couleur": "rose",
    "taille": "medium",
    "typeTissu": "coton",
    "prix": 7.0
  }
]
```



**Code retour attendu** : `200 OK`  
**Réponse attendue** :
```json
{
  "identifiant": 1,
  "couleur": "rouge",
  "taille": "large",
  "typeTissu": "laine",
  "prix": 8.5
}
```


### API Ventes

#### 1. Lister toutes les ventes
**Description** : Récupère la liste complète des ventes effectuées.

- **Type de requête** : `GET`
- **Chemin** : `/ventes`
- **Corps de requête** : Aucun
- **Code retour attendu** : `200 OK`

**Réponse attendue** :
```json
[
  {
    "identifiant": 1,
    "dateVente": "Dec 16, 2024, 2:30:00 PM",
    "total": 0.0,
    "chaussettes": [
      {
        "identifiant": 5,
        "couleur": "noir",
        "taille": "medium",
        "typeTissu": "coton",
        "prix": 6.0
      },
      {
        "identifiant": 12,
        "couleur": "blanc",
        "taille": "small",
        "typeTissu": "laine",
        "prix": 8.0
      }
    ]
  }
]
```

---
