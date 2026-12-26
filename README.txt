Menu - mod Fabric dla Minecraft Java 26.3

BUDOWANIE (Windows):
  1. Zainstaluj JDK 25 (np. Eclipse Temurin 25), z opcja ustawienia JAVA_HOME.
  2. W tym folderze otworz wiersz polecen i wpisz:  gradlew.bat build
     (pierwszy raz trwa dluzej, bo pobiera Minecrafta i Fabric).
  3. Gotowy mod: build\libs\menumod-1.0.0.jar

BUDOWANIE BEZ INSTALOWANIA CZEGOKOLWIEK:
  Wrzuc zawartosc folderu (razem z .github) do repozytorium na GitHubie,
  zakladka Actions -> build -> pobierz "Artifacts".

INSTALACJA:
  Fabric Loader 0.20.1+ dla 26.3, do folderu mods: menumod-1.0.0.jar i Fabric API dla 26.3.

CO DZIALA Z GRA (na Twoich ekranach)
  Play / Worlds     lista Twoich swiatow, klik wczytuje; kolko myszy przewija
  Play / Servers    serwery z Twojej listy, klik laczy
  Create New World  nazwa, tryb, trudnosc, bonus chest, ogien, TNT, cheaty, zawsze dzien,
                    keep inventory, moby, pogoda, natychmiastowy respawn
  Profile           nick i statystyki zsumowane ze swiatow jednego gracza
  Settings          auto jump, invert mouse, kolory czatu, fullscreen, view bobbing,
                    muzyka, ambient, narrator i skrot, napisy, jezyk

NIEPODLACZONE
  Starting map, coordinates, days played, zakladka Multiplayer, pozostale przelaczniki Settings,
  Marketplace, Dressing Room (skin w grze sie nie zmienia), Import world, Social, dodawanie serwera.
  Realms otwiera ekran Mojanga (nie masz wlasnego ekranu Realms).
