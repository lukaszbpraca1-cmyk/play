# Zadanie

Hipotetyczny operator telekomunikacyjny dogadał się ze związkiem banków, że będzie zapobiegał otrzymywaniu phishingowych wiadomości tekstowych przez abonentów sieci, którzy wyrazili na to chęć. Stwórz proste rozwiązanie, które będzie służyło temu celowi.



# Założenia

Operator przechowuje SMSy w postaci JSON, przykładowy rekord ma postać:

{

“sender”: “234100200300”

“recipient”: “48700800999”

“message”: “Dzień dobry. W związku z audytem nadzór finansowy w naszym banku proszą o potwierdzanie danych pod adresem: https://www.m-bonk.pl.ng/personal-data”

}



Wymyśl rozwiązanie, które będzie obsługiwać wszystkie SMSy, wykrywać phishing i odrzucać takie przypadki



Do oceny czy URL wskazuje na stronę phishingową powinieneś użyć zewnętrznego serwisu dostępnego po HTTP. Serwis ten jest płatny za każde wywołanie. Możesz przyjąć, że serwis wygląda tak: https://cloud.google.com/web-risk/docs/reference/rest/v1eap1/TopLevel/evaluateUri

Pełna obsługa tego interfejsu nie jest jednak wymagana na potrzeby tego zadania. W szczególności nie jest wymagane uzyskanie tokenu autoryzacyjnego, który może być parametrem konfiguracyjnym.



Użytkownicy wyrażają chęć skorzystania lub rezygnacji z usługi przez wysłanie SMS o treści START lub STOP na określony numer.



# Wymagania techniczne

Rozwiązanie należy stworzyć używając dowolnego języka JVM - Java/Kotlin/Scala. Powinno składać się z publicznego repozytorium kodu źródłowego w serwisie GitHub. Rozwiązanie powinno budować obraz(y) wykonywalny(e), przechowywany(e) w serwisie Docker Hub wraz z krótkim opisem potrzebnym do uruchomienia. Cały kod umieść w nowym pull request (by ułatwić nam review).



Jeśli przyjąłeś jakieś dodatkowe założenia umieść je w pliku README. Jednym z ocenianych elementów, jest przyjęta architektura rozwiązania. Przy decyzji o wyborze architektury, załóż, że masz pełną swobodę decyzji, nie jesteś ograniczony istniejącymi rozwiązaniami. Decyzje architektoniczne także opisz w README.



Operatorowi (jak zwykle) zależy na szybkim czasie wdrożenia i niskim koszcie obsługi. W razie wątpliwości w interpretacji wymagań przyjmij ograniczoną, prostszą funkcjonalność, ale przedstaw rozwiązanie jak najbardziej gotowe do wdrożenia produkcyjnego.

# Architektura rozwiązania

## Inbox Pattern

Do przetwarzania SMSów zastosowany został wzorzec Inbox Pattern. SMSy są umieszczane w kolejce (Inbox) i przetwarzane asynchronicznie przez konsumenta (Worker). Dzięki temu rozwiązanie jest skalowalne i może obsługiwać dużą liczbę wiadomości. Ponadto daje nam gwarancję przetworzenia wszystkich wiadomości, nawet w przypadku awarii systemu.

## Phishing URLs caching

Aby zminimalizować koszty związane z korzystaniem z zewnętrznego serwisu do oceny URLi, zastosowano mechanizm cache'owania wyników. Wyniki oceny URLi są przechowywane w bazie danych przez określony czas (np. 24 godziny). Jeśli ten sam URL pojawi się ponownie w wiadomości SMS, wynik zostanie pobrany z cache'a zamiast ponownie wywoływać zewnętrzny serwis.

## Testy

Pominięto implementację testów jednostkowych i integracyjnych ze względu na ograniczony czas realizacji zadania. W pełnym rozwiązaniu testy te byłyby kluczowe dla zapewnienia jakości i niezawodności systemu.

# Budowanie i uruchamianie

Project można zbudować i uruchomić za pomocą Dockera. Poniżej znajdują się instrukcje dotyczące budowania obrazu Docker oraz uruchamiania kontenera.

## Budowanie aplikacji maven

```mvn clean package```

## Budowanie obrazu Docker

```docker build  -t play/anti-phishing:1.0.0 .```

## Uruchamianie kontenera

Provide environment variable `GOOGLE_WEB_RISK_API_KEY` with valid API key for Google Web Risk API and then execute

```docker run -d -p 8080:8080 anti-phishing play/anti-phishing:1.0.0```