
## Groupe
- Groupe Brault_Janin_Mougenot

## Routes implémentées et test
- GET:'/grids', route implémentée et fonctionelle. TEST:via backend
- GET:'/grid/:id', route implémentée et fonctionelle. TEST:via backend
- GET:'grid/:id/production', route implémentée et fonctionelle. TEST:via backend via lien
- GET:'grid/:id/consumption', route implémentée et fonctionelle. TEST:via backend via lien

- GET:'/persons', route implémentée et fonctionelle. TEST: backend avec ajout et delete de person
- GET:'/person/:id', route implémentée et fonctionelle. TEST:backend avec POST de person
- POST:'/person/:id', route implémentée et fonctionelle. TEST:frontend avec modification de personne (tout les champs)
- DELETE:'/person/:id', route implémentée et fonctionelle. TEST:Suppression de personne et relance du docker
- PUT:'person/id', route implémentée et fonctionelle. TEST:Ajout de person avec des champs vide

- GET:'sensor/:id', route implémentée et fonctionelle. TEST:backend (et exemples proposés)
- GET:'sensor/:kind', route implémentée et fonctionelle. TEST:backend de l'exemple puis ajout après l'ajout de sensors

- GET:'/consumers', route implémentée et focntionelle. TEST:sur les exemples
- GET:'/producers', route implémentée et focntionelle. TEST:sur les exemples

- POST:'sensor/:id', route implémentée et fonctionelle. TEST:rfontend après modification de sensor sur tout les champs

- GET:'/measurement/:id', route implémentée et fonctionelle. TEST:sur exemple (backend)
- GET:'/measurement/:id/values', route implémentée et fonctionelle. TEST sur exemples (backend), REMARQUE:mauvais id pour le 2ond exemple

- POST:'/ingress/windturbine', route implémentée et semi-fonctionelle. TEST:PAS de test, lors de l'appel, s'il n'existe aucune mesure avec le même 'name' que la key passé, alors aucun datapoint n'est crée
- 'UDP 12345', 'route' implémentée mais non fonctionelle. ERREUR DE COMPILATION NON SOLVE (même soucis avec aucun datapoint n'est crée que POST windturbine)

Conséquence : Nécéssite d'initialiser les datapoint (en particulier celui avec name:'total_energy_produce')

REMARQUE1 : Nous n'avons pas assez pris en compte la mise en place d'un code commenté et résistant
REMARQUE2 : Nous n'avons pas utilisé git (suite vote au sein du groupe)
REMARQUE3 : Certaine parties sont fonctionelle mais pas idéale dans l'implémentation (toJson entre Sensor et SolarPanel par exemple, ici c'est Sensor.toJson qui prend en compte les autres, il faudrait utiliser des appel à la class parent (super.toJson))

## Mise en place

- Placez vous dans ce répertoire et exécutez la commande `docker compose up -d` pour lancer le serveur postgresql
- Lancez le projet avec `./gradlew.bat run` (utilisez `gradlew` sur macOS / linux)

Le backend est accessible sur le port `8080`, le frontend est accessible [ici](http://localhost:8082).
Une interface web pour administrer la base de données est accessible [ici](http://localhost:80801), sélectionnez `PostgreSQL` comme système, `db` comme serveur et `test` comme utilisateur/mot de passe/base de données. 