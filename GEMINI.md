# Kontekst projektu: SmartSpace (Java 25 / Maven / Jakarta Servlet / JPA / MVC)

Pracujesz nad projektem akademickim **SmartSpace** — aplikacją webową w Javie (WAR / Jakarta Servlet / JPA) służącą do zarządzania rezerwacjami zasobów (sale, biurka, sprzęt). Projekt jest realizowany etapami według rygorystycznych wytycznych uczelnianych (obecny stan: ukończony prototyp ćwiczenia nr 6 — warstwa bazy danych JPA).

## 1. Stos technologiczny i konfiguracja środowiska (`pom.xml`)
- **Język:** Java 25 (`<maven.compiler.release>25</maven.compiler.release>`)
- **Budowanie i pakowanie:** Apache Maven (`<packaging>war</packaging>`, `maven-war-plugin:3.4.0`, `maven-javadoc-plugin:3.11.2`)
- **Lombok:** wersja **`1.18.48`** wraz z `maven-compiler-plugin` w wersji **`3.14.1`** (krytyczne dla kompatybilności z JDK 25 — nie obniżaj tych wersji, ponieważ starszy Lombok powoduje błąd kompilatora `TypeTag :: UNKNOWN`).
- **Warstwa webowa i serwer:** Jakarta EE 11 Web (`jakarta.platform:jakarta.jakartaee-web-api:11.0.0`, `<scope>provided</scope>`), serwer docelowy **Payara Server 7.2026.11**, statyczne formularze HTML bez JavaScript (`src/main/webapp/index.html`, `WEB-INF/web.xml` w wersji 6.1).
- **Warstwa bazodanowa (od ćw. 6):** Jakarta Persistence (JPA 3.0, `RESOURCE_LOCAL`), dostawca **EclipseLink** (`org.eclipse.persistence:org.eclipse.persistence.jpa:4.0.5`), baza danych **Apache Derby 10.14.2.0** (`org.apache.derby:derbyclient:10.14.2.0`, oraz `org.apache.derby:derby:10.14.2.0` w `<scope>test</scope>`).
- **Testy:** JUnit 5 (`org.junit.jupiter:junit-jupiter:5.11.4`) + `maven-surefire-plugin:3.5.2`.

## 2. Architektura i aktualna struktura projektu (`com.mycompany.smartspace`)
Projekt ściśle przestrzega wzorca **MVC** (Model-View-Controller):
- `com.mycompany.smartspace.model`
  - `ResourceType.java` — `enum` definiujący kategorie zasobów (`ROOM`, `DESK`, `EQUIPMENT`, `OTHER`) z czytelnymi nazwami (`displayName`).
  - `Reservation.java` — niemodyfikowalny `record` przechowujący dane rezerwacji (`resourceId`, `resourceType`, `user`, `startHour`, `endHour`) oraz metodę formatującą `getDetails()`.
  - `SpaceManager.java` — logika biznesowa przechowująca kolekcję `List<Reservation>`. Waliduje dane (m.in. przy użyciu adnotacji `@NonNull` z Lomboka), wykrywa konflikty czasowe oraz filtruje rezerwacje (`filterReservations`) przy użyciu **Java Streams i wyrażeń lambda**. Getter `getReservations()` celowo zwraca widok niemodyfikowalny (`Collections.unmodifiableList`).
  - `SmartSpaceException.java` — własny wyjątek kontrolowany (checked exception) dla błędów logiki biznesowej i walidacji.
- `com.mycompany.smartspace.persistence` (od prototypu ćw. 6)
  - `SpaceResourceEntity.java` — encja JPA mapowana na tabelę `SPACE_RESOURCE`, strona nadrzędna relacji `1:N` (`@OneToMany`) z `ReservationEntity`.
  - `ReservationEntity.java` — encja JPA mapowana na tabelę `SPACE_RESERVATION`, strona podrzędna relacji `N:1` (`@ManyToOne`, klucz obcy `RESOURCE_ID`).
  - `JpaSpaceStorage.java` — warstwa dostępu do danych JPA realizująca operacje zapisu (`saveResource`, `saveReservation`) oraz odczytu z użyciem zapytań JPQL (`findAllResources`, `findAllReservations`, `findReservationsByResourceType`) z transakcjami `RESOURCE_LOCAL` (w prototypie ćw. 6 bez obsługi wyjątków i bez podpięcia pod serwlety WWW).
  - `src/main/resources/META-INF/persistence.xml` — jednostka trwałości `SmartSpacePU` (JPA `version="3.0"`, `RESOURCE_LOCAL`, EclipseLink, Apache Derby Network `jdbc:derby://localhost:1527/smartspace;create=true`, strategia `create`).
- `com.mycompany.smartspace.controller`
  - `SpaceManagerContextListener.java` — `@WebListener` + `@Log`, inicjalizuje jedną współdzieloną instancję modelu `SpaceManager` w `ServletContext` przy starcie aplikacji webowej (bez użycia `static` dla obiektu modelu).
  - `WebHelper.java` — klasa pomocnicza obsługująca bezpieczne ciastka kodowane URL-em (`URLEncoder`/`URLDecoder`, bez spacji/przecinków i bez użycia tablic), escapowanie HTML oraz spójne renderowanie stron błędów.
  - `AddReservationServlet.java` — `@WebServlet("/add-reservation")` + `@Log`, obsługuje żądania `GET` i `POST` jednakowo przez `processRequest`, waliduje brakujące i błędne parametry, raportuje wyjątki z modelu do klienta, zapisuje ciastka (`smartspace_last_user`, `smartspace_last_resource`, `smartspace_booking_count`) i przekierowuje na widok listy rezerwacji.
  - `ReservationsServlet.java` — `@WebServlet("/reservations")` + `@Log`, obsługuje `GET` i `POST` jednakowo przez `processRequest`, waliduje parametr filtra kategorii, odczytuje/zapisuje i wykorzystuje ciastka (wyświetla podsumowanie ciastek u klienta, wyróżnia rezerwacje ostatniego użytkownika z ciastka, wspiera ponowne użycie zapisanego filtra kategorii `smartspace_last_filter_type`) oraz renderuje tabelę HTML pętlą **`for-each`**.
- **Widok (`src/main/webapp/`):**
  - `index.html` — czysta formatka HTML (bez JavaScript) do dodawania nowych rezerwacji oraz filtrowania/przeglądania istniejących rezerwacji (w tym link do filtra zapisanego w ciastku).
  - `WEB-INF/web.xml` — deskryptor aplikacji webowej Jakarta EE 11 (Servlet 6.1).
- **Dokumentacja:** Każdy pakiet (włącznie z testami) zawiera plik `package-info.java`, a wszystkie klasy, metody i pola posiadają pełny Javadoc w języku angielskim (`@author`, `@version`, `@param`, `@return`, `@throws`).
- **Testy (`src/test/java/com/mycompany/smartspace/`):**
  - `model/SpaceManagerTest.java` oraz `model/ReservationTest.java` — zestaw 14 sparametryzowanych metod testowych JUnit 5 (53 wykonania) pokrywających wszystkie publiczne metody logiki modelu.
  - `persistence/JpaSpaceStorageTest.java` — sparametryzowany test JUnit 5 weryfikujący generowanie schematu obu powiązanych tabel, zapis encji i odczyt JPQL na wbudowanej bazie Apache Derby 10.14.2.0 w pamięci.

## 3. Żelazne zasady i ograniczenia akademickie (NIE ŁAMAĆ!)
1. **Całkowity zakaz tablic (`[]`):** W całym kodzie nie wolno używać tablic. Wszędzie używamy kolekcji (`List`, `ArrayList`, `Stream`).
2. **Obowiązkowy Lombok:** Zachowaj i stosuj adnotacje Lomboka (`@Log`, `@NonNull`, `@Getter`, `@Setter`, `@NoArgsConstructor` itp.) wszędzie tam, gdzie skracają kod.
3. **Wymagane konstrukcje Javy:** Zachowaj `record` (`Reservation`), `enum` (`ResourceType`), pętle `for-each` oraz strumieniowe przetwarzanie danych (`Stream` + lambdy).
4. **Architektura webowa MVC (od ćw. 5):**
   - Widok realizowany jest przez formatki HTML **bez JavaScript** (`src/main/webapp/index.html` oraz odpowiedzi HTML; w atrybucie `action` znacznika `<form>` nazwę usługi podajemy **bez ukośnika** na początku), a kontrolery przez serwlety Jakarta (`@WebServlet`).
   - Aplikacja działa na **Payara Server 7.2026.11** (Jakarta EE 11 Web).
   - Jednokrotne tworzenie obiektu modelu `SpaceManager` w `ServletContext` (bez użycia słowa kluczowego `static` dla modelu) i współdzielenie go między minimum dwoma serwletami (logika + historia/kolekcja).
   - **Jednakowa obsługa metod GET i POST bez duplikacji kodu** we wszystkich serwletach (wspólna metoda `processRequest`).
   - **Informowanie klienta** o braku i błędnych danych w wywołaniu usługi oraz o wyjątkach występujących w modelu (czytelne odpowiedzi HTML zamiast surowych błędów HTTP 500).
   - **Wykorzystanie ciastek:** zapis, odczyt (bez użycia tablic), realne użycie w logice programu (inne niż w programie demonstracyjnym) oraz wyświetlanie odczytanych danych u klienta. Wartości ciastek muszą być bezpiecznie zakodowane (bez spacji ani przecinków — `URLEncoder`/`URLDecoder`).
5. **Warstwa bazodanowa JPA (od ćw. 6):**
   - Schemat relacyjnej bazy danych z minimum dwiema tabelami połączonymi relacją (`SPACE_RESOURCE` 1:N `SPACE_RESERVATION` przez klucz obcy `RESOURCE_ID`).
   - Dostawca trwałości **EclipseLink** + serwer bazy danych **Apache Derby 10.14.2.0** (nie nowszy!).
   - `META-INF/persistence.xml` z `version="3.0"` oraz `transaction-type="RESOURCE_LOCAL"` (transakcje zarządzane przez `EntityManager`, bez JTA).
   - Operacje zapisu (`persist`) i odczytu (zapytania **JPQL**) z powiązanych tabel.
6. **Zakaz wypisywania na konsolę:** W aplikacji i testach nie wolno używać `System.out.println` ani `System.err.println`. Diagnostyka odbywa się przez logger Lomboka (`log`).
7. **Język kodu i dokumentacji:** Cały kod źródłowy, komentarze, komunikaty UI, wyjątki oraz dokumentacja Javadoc muszą być pisane po **angielsku** (konwencja nazewnicza Javy). Pełny Javadoc wymagany jest dla **wszystkich pakietów, klas, metod i pól (włączając testy i składniki aplikacji web)** z obowiązkowymi znacznikami `@author Paweł Kłosek`, `@version`, `@param`, `@return`, `@throws`. Ze mną rozmawiaj po **polsku**.
8. **Testy jednostkowe (JUnit 5):** Każda nowo dodana lub zmodyfikowana publiczna metoda w pakiecie `model` (poza konstruktorami, getterami i setterami) musi posiadać testy jednostkowe obejmujące przypadki poprawne, domenowe graniczne oraz niepoprawne (wymuszające rzucenie wyjątków). Ponadto (od wersji finalnej ćw. 4):
   - **Wszystkie testy muszą być sparametryzowane** (`@ParameterizedTest`, np. `@CsvSource`, `@MethodSource` — bez zwykłych adnotacji `@Test`).
   - **Nie testujemy wartościami granicznymi typów prostych** (np. `Integer.MIN_VALUE`, `Integer.MAX_VALUE`), lecz wartościami granicznymi domeny (np. godziny `0`, `1`, `23`, `24`).
   - **Wszystkie asercje muszą zawierać parametr komunikatu** wyświetlanego przy niespełnieniu asercji.
   - **Testy muszą być odpowiednio skomentowane po angielsku** (od wersji finalnej ćw. 5 w formie pełnego Javadoc).
   - **Brak nadmiarowych wyrażeń i komentarzy** w całym projekcie (w tym domyślnych nagłówków licencyjnych z NetBeans).
9. **Automatyczna aktualizacja kontekstu (`GEMINI.md`):** Gdy wkleję Ci treść instrukcji do kolejnego ćwiczenia lub uwagi z recenzji od prowadzącego, zaktualizuj ten plik (`GEMINI.md`): zmień informację o obecnym etapie projektu, dopisz nowe wymogi techniczne do tej listy oraz uzupełnij strukturę pakietów o nowe klasy. Nie usuwaj wymagań z wcześniejszych ćwiczeń, ponieważ obowiązują one kumulatywnie.
