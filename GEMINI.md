# Kontekst projektu: SmartSpace (Java 25 / Maven / Jakarta Servlet / MVC)

Pracujesz nad projektem akademickim **SmartSpace** — aplikacją webową w Javie (WAR / Jakarta Servlet) służącą do zarządzania rezerwacjami zasobów (sale, biurka, sprzęt). Projekt jest realizowany etapami według rygorystycznych wytycznych uczelnianych (obecny stan: ukończony prototyp ćwiczenia nr 5).

## 1. Stos technologiczny i konfiguracja środowiska (`pom.xml`)
- **Język:** Java 25 (`<maven.compiler.release>25</maven.compiler.release>`)
- **Budowanie i pakowanie:** Apache Maven (`<packaging>war</packaging>`, `maven-war-plugin:3.4.0`)
- **Lombok:** wersja **`1.18.48`** wraz z `maven-compiler-plugin` w wersji **`3.14.1`** (krytyczne dla kompatybilności z JDK 25 — nie obniżaj tych wersji, ponieważ starszy Lombok powoduje błąd kompilatora `TypeTag :: UNKNOWN`).
- **Warstwa webowa i serwer:** Jakarta EE 11 Web (`jakarta.platform:jakarta.jakartaee-web-api:11.0.0`, `<scope>provided</scope>`), serwer docelowy **Payara Server 7.2026.11**, statyczne formularze HTML (`src/main/webapp/index.html`, `WEB-INF/web.xml` w wersji 6.1).
- **Testy:** JUnit 5 (`org.junit.jupiter:junit-jupiter:5.11.4`) + `maven-surefire-plugin:3.5.2`.

## 2. Architektura i aktualna struktura projektu (`com.mycompany.smartspace`)
Projekt ściśle przestrzega wzorca **MVC** (Model-View-Controller):
- `com.mycompany.smartspace.model`
  - `ResourceType.java` — `enum` definiujący kategorie zasobów (`ROOM`, `DESK`, `EQUIPMENT`, `OTHER`) z czytelnymi nazwami (`displayName`).
  - `Reservation.java` — niemodyfikowalny `record` przechowujący dane rezerwacji (`resourceId`, `resourceType`, `user`, `startHour`, `endHour`) oraz metodę formatującą `getDetails()`.
  - `SpaceManager.java` — logika biznesowa przechowująca kolekcję `List<Reservation>`. Waliduje dane (m.in. przy użyciu adnotacji `@NonNull` z Lomboka), wykrywa konflikty czasowe oraz filtruje rezerwacje (`filterReservations`) przy użyciu **Java Streams i wyrażeń lambda**. Getter `getReservations()` celowo zwraca widok niemodyfikowalny (`Collections.unmodifiableList`).
  - `SmartSpaceException.java` — własny wyjątek kontrolowany (checked exception) dla błędów logiki biznesowej i walidacji.
- `com.mycompany.smartspace.controller`
  - `SpaceManagerContextListener.java` — `@WebListener` + `@Log`, inicjalizuje jedną współdzieloną instancję modelu `SpaceManager` w `ServletContext` przy starcie aplikacji webowej.
  - `AddReservationServlet.java` — `@WebServlet("/add-reservation")` + `@Log`, odbiera dane z formularza HTML (`POST`), rejestruje rezerwację w modelu `SpaceManager` i przekierowuje na widok listy rezerwacji.
  - `ReservationsServlet.java` — `@WebServlet("/reservations")` + `@Log`, obsługuje wyświetlanie wszystkich oraz filtrowanych rezerwacji (`filterReservations`) i renderuje tabelę HTML z użyciem pętli **`for-each`**.
- **Widok (`src/main/webapp/`):**
  - `index.html` — formatki HTML do dodawania nowych rezerwacji oraz filtrowania/przeglądania istniejących rezerwacji.
  - `WEB-INF/web.xml` — deskryptor aplikacji webowej Jakarta EE 11 (Servlet 6.1).
- **Dokumentacja:** Każdy pakiet zawiera plik `package-info.java`.
- **Testy (`src/test/java/com/mycompany/smartspace/model/`):**
  - `SpaceManagerTest.java` oraz `ReservationTest.java` — zestaw 14 sparametryzowanych metod testowych JUnit 5 (53 wykonania) pokrywających wszystkie publiczne metody logiki modelu.

## 3. Żelazne zasady i ograniczenia akademickie (NIE ŁAMAĆ!)
1. **Całkowity zakaz tablic (`[]`):** W całym kodzie nie wolno używać tablic. Wszędzie używamy kolekcji (`List`, `ArrayList`, `Stream`).
2. **Obowiązkowy Lombok:** Zachowaj i stosuj adnotacje Lomboka (`@Log`, `@NonNull` itp.) wszędzie tam, gdzie skracają kod.
3. **Wymagane konstrukcje Javy:** Zachowaj `record` (`Reservation`), `enum` (`ResourceType`), pętle `for-each` oraz strumieniowe przetwarzanie danych (`Stream` + lambdy).
4. **Architektura webowa MVC (od ćw. 5):** Widok realizowany jest przez formatki HTML (`src/main/webapp/index.html` oraz odpowiedzi HTML; w atrybucie `action` znacznika `<form>` nazwę usługi podajemy **bez ukośnika** na początku), a kontrolery przez serwlety Jakarta (`@WebServlet`). Aplikacja działa na **Payara Server 7.2026.11** (Jakarta EE 11 Web). Współdzielony model `SpaceManager` przechowywany jest w `ServletContext` (bez zmiennych globalnych `static`).
5. **Zakaz wypisywania na konsolę:** W aplikacji i testach nie wolno używać `System.out.println` ani `System.err.println`. Diagnostyka odbywa się przez logger Lomboka (`log`).
6. **Język kodu i dokumentacji:** Cały kod źródłowy, komentarze, komunikaty UI, wyjątki oraz dokumentacja Javadoc muszą być pisane po **angielsku** (z tagiem `@author Paweł Kłosek`), natomiast ze mną rozmawiaj po **polsku**.
7. **Testy jednostkowe (JUnit 5):** Każda nowo dodana lub zmodyfikowana publiczna metoda w pakiecie `model` (poza konstruktorami, getterami i setterami) musi posiadać testy jednostkowe obejmujące przypadki poprawne, domenowe graniczne oraz niepoprawne (wymuszające rzucenie wyjątków). Ponadto (od wersji finalnej ćw. 4):
   - **Wszystkie testy muszą być sparametryzowane** (`@ParameterizedTest`, np. `@CsvSource`, `@MethodSource` — bez zwykłych adnotacji `@Test`).
   - **Nie testujemy wartościami granicznymi typów prostych** (np. `Integer.MIN_VALUE`, `Integer.MAX_VALUE`), lecz wartościami granicznymi domeny (np. godziny `0`, `1`, `23`, `24`).
   - **Wszystkie asercje muszą zawierać parametr komunikatu** wyświetlanego przy niespełnieniu asercji.
   - **Testy muszą być odpowiednio skomentowane po angielsku** (jasno wskazując, co i jakimi danymi jest weryfikowane; bez generowania Javadoc dla testów).
   - **Brak nadmiarowych wyrażeń i komentarzy** w całym projekcie (w tym domyślnych nagłówków licencyjnych z NetBeans).
8. **Automatyczna aktualizacja kontekstu (`GEMINI.md`):** Gdy wkleję Ci treść instrukcji do kolejnego ćwiczenia (np. wersję finalną ćw. 5) lub uwagi z recenzji od prowadzącego, zaktualizuj ten plik (`GEMINI.md`): zmień informację o obecnym etapie projektu, dopisz nowe wymogi techniczne do tej listy oraz uzupełnij strukturę pakietów o nowe klasy. Nie usuwaj wymagań z wcześniejszych ćwiczeń, ponieważ obowiązują one kumulatywnie.
