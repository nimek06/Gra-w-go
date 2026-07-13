================================================================================
           PROJEKT: GRA SIECIOWA "CHIŃSKIE WARCABY" (LOGIKA GO)
================================================================================

OPIS PROJEKTU:
--------------
Prosta gra planszowa oparta na architekturze Klient-Serwer napisana w Javie.
Mimo nazwy projektu, zaimplementowana logika (oddechy pionków) przypomina 
uproszczoną grę Go 

Gra obsługuje dwóch graczy, czat tekstowy oraz dynamiczny rozmiar planszy.

WYMAGANIA:
----------
1. Java JDK 11+
2. Apache Maven (do kompilacji i uruchomienia)

================================================================================
                            INSTRUKCJA URUCHOMIENIA
================================================================================

1. URUCHOMIENIE SERWERA
   Serwer musi zostać uruchomiony jako pierwszy. Nasłuchuje na porcie 11311.
   
   Komenda:
   mvn exec:java -Dexec.mainClass="com.serwer.WarcabySerwer"

2. URUCHOMIENIE KLIENTÓW
   Należy uruchomić dwie osobne instancje klienta (w osobnych terminalach).
   
   Komenda:
   mvn exec:java -Dexec.mainClass="com.klient.WarcabyKlientMain"

   PRZYDZIAŁ RÓL:
   - Pierwszy klient: Otrzymuje kolor 'C' (Czarny). Jest GOSPODARZEM.
   - Drugi klient:    Otrzymuje kolor 'B' (Biały).
   - Kolejni klienci: Zostaną odrzuceni komunikatem "Serwer pełny".

================================================================================
                            DOSTĘPNE KOMENDY
================================================================================

Komendy wpisujemy w konsoli klienta po połączeniu z serwerem. Wielkość liter
nie ma znaczenia (np. START, start, Start).

  +------------------+-------------------------------------------------------+
  | KOMENDA          | OPIS I SKŁADNIA                                       |
  +------------------+-------------------------------------------------------+
  | START [n]        | Rozpoczyna grę na planszy o wymiarach n x n.          |
  |                  | Dostępne tylko dla gracza 'C' po dołączeniu rywala.   |
  |                  | Przykład: START 9                                     |
  +------------------+-------------------------------------------------------+
  | RUCH [w] [k]     | Stawia pionek na polu: wiersz [w], kolumna [k].       |
  |                  | Przykład: RUCH 3 5                                    |
  +------------------+-------------------------------------------------------+
  | CZAT [wiadomość] | Wysyła wiadomość tekstową do drugiego gracza.         |
  |                  | Przykład: CZAT Witaj w grze                           |
  +------------------+-------------------------------------------------------+
  | TEST             | Sprawdza połączenie z serwerem (Echo).                |
  +------------------+-------------------------------------------------------+
  | QUIT             | Zamyka klienta i rozłącza z serwerem.                 |
  +------------------+-------------------------------------------------------+

================================================================================
                                ZASADY GRY
================================================================================

1. PLANSZA I PIONKI
   Gra toczy się na planszy o rozmiarze zdefiniowanym przy starcie (np. 9x9, 19x19).
   Pionki stawiane są na przecięciach linii.

2. ODDECHY (LOGIKA ZBIJANIA)
   System gry oblicza tzw. "oddechy" dla każdego pionka.
   - Oddech to puste pole sąsiadujące z pionkiem (góra, dół, lewo, prawo).
   - Grupy pionków dzielą oddechy.
   - Jeśli pionek lub grupa straci wszystkie oddechy (zostanie otoczona),
     jest usuwana z planszy (zbijana).

3. TURY
   - Grę zawsze rozpoczyna gracz Czarny ('C').
   - Tura zmienia się automatycznie po wykonaniu poprawnego ruchu.

================================================================================
                            STRUKTURA KODU
================================================================================

- com.serwer
  Odpowiada za warstwę sieciową. Klasa `BroadcastSystem` zarządza komunikacją
  pomiędzy `GameControler` a wątkami graczy (`KlientHandler`).

- com.komendy
  Implementacja wzorca Command (`KomendaManager`). Parsuje tekst wpisany przez
  gracza i mapuje go na odpowiednie klasy logiczne (np. `RuchKomenda`).

- com.kontrolagry
  Logika biznesowa gry.
  - `GameControler`: Zarządza stanem, turami i walidacją.
  - `Board`: Przechowuje stan planszy i sprawdza logikę oddechów.
