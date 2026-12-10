// Fichier de build "racine" : equivalent du package.json a la racine d'un monorepo.
// Il ne declare que les plugins disponibles pour les sous-modules (ici : le seul module "app").
plugins {
    id("com.android.application") version "8.13.2" apply false
}
