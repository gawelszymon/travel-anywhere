# Strategia testów Travel Anywhere

## Zakres i uruchamianie

Testy interfejsu znajdują się w `travel-anywhere-ui`; backendowe testy osoby A pozostają w `travel-anywhere-be` i `travel-anywhere-be-qa`. Testy UI nie wymagają prawdziwego tokenu ATK ani dostępności zewnętrznego API — żądania do backendu w scenariuszach systemowych są przechwytywane i zwracają kontrolowane dane.

| Poziom | Miejsce i narzędzia | Co sprawdza | Uruchomienie |
|---|---|---|---|
| Unit | `travel-anywhere-ui/components/__tests__/HotelReservationForm.test.tsx`, Jest + React Testing Library | Wymagane pola, odrzucenie daty końcowej wcześniejszej niż początkowa, poprawne wysłanie danych i typów | `cd travel-anywhere-ui && npm test` |
| Integration | `travel-anywhere-ui/app/bookings/__tests__/page.test.tsx`, Jest + React Testing Library | Widok rezerwacji z odpowiedzią API: lista, pusty wynik, błąd i zamknięcie komunikatu | `cd travel-anywhere-ui && npm test` |
| System | `travel-anywhere-ui-qa/src/main/java/com/sabre/profilesui/qa/BasicTests.java`, Playwright + TestNG | Widok logowania, logowanie testowym ATK i przekierowanie, lista rezerwacji oraz pusty wynik w przeglądarce | Uruchom UI na `http://localhost:3000`, następnie `cd travel-anywhere-ui-qa && mvn test` |

Przed pierwszym uruchomieniem Playwright należy pobrać przeglądarkę Chromium poleceniem `mvn exec:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"`.

## Przypadki brzegowe

- Puste pola i niepoprawne dane formularza nie mogą utworzyć rezerwacji.
- Data końcowa wcześniejsza od początkowej musi zostać odrzucona.
- Widok rezerwacji musi obsłużyć zarówno pustą listę, jak i nieudaną odpowiedź API; błąd można zamknąć.
- Testy systemowe używają atrap odpowiedzi HTTP, aby nie tworzyć rzeczywistych rezerwacji i nie zależeć od dostępności usług zewnętrznych.

## Raportowanie

Każdy znaleziony defekt należy dopisać do `errors-ui.txt` lub `errors-be.txt` w formacie: identyfikator, opis, kroki reprodukcji, wynik aktualny, oczekiwany oraz test potwierdzający. `errors.txt` jest wspólnym zestawieniem raportów obu części. Stan znanych problemów UI/BE zebrano w tych plikach.

## Organizacja pracy

Zakres UI obejmuje osobny katalog `travel-anywhere-ui` i `travel-anywhere-ui-qa`; część BE pozostaje własnością osoby A. Przy pracy grupowej zmiany powinny trafiać na osobne gałęzie i być łączone przez Pull Request z przeglądem. W tym zadaniu nie wskazano PR-ów do przeglądu.
