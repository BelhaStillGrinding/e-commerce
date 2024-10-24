### Sistema di gestione di ordini e prodotti con logiche di business

La tua azienda sta sviluppando un sistema backend per la gestione degli ordini e dei prodotti. Ogni ordine può contenere più prodotti, ma il sistema deve rispettare diverse **logiche di business** durante la creazione, aggiornamento e cancellazione degli ordini. 

### **Controlli di business che devono essere implementati**:
1. **Verifica disponibilità prodotti**:
   - Ogni volta che viene creato un nuovo ordine, il sistema deve verificare che i prodotti associati abbiano disponibilità sufficiente (quantità > 0). Se uno o più prodotti non sono disponibili, l'ordine deve essere rifiutato.
   
2. **Verifica del totale dell'ordine**:
   - Se il totale dell'ordine supera una soglia predefinita (es. 1000 EUR), l'ordine deve essere rifiutato. Questo controllo è volto a prevenire ordini non autorizzati o fraudolenti.

3. **Calcolo del totale dell'ordine**:
   - Durante la creazione o l'aggiornamento di un ordine, il sistema deve ricalcolare il totale dell'ordine in base al prezzo dei prodotti selezionati e alla loro quantità, garantendo che il totale sia sempre aggiornato correttamente.

4. **Limite sul numero di prodotti per ordine**:
   - Un ordine non può contenere più di 10 prodotti. Se viene tentata la creazione di un ordine con più di 10 prodotti, il sistema deve lanciare un'eccezione e rifiutare l'operazione.

5. **Verifica dello stato dell'ordine**:
   - Un ordine può essere **annullato** solo se è nello stato `PENDING`. Se si tenta di annullare un ordine nello stato `COMPLETATO` o `ANNULLATO`, il sistema deve bloccare l'operazione e notificare l'errore.

6. **Cancellazione degli ordini**:
   - Un ordine completato (stato `COMPLETATO`) non può essere cancellato. Se si tenta di cancellare un ordine completato, il sistema deve generare un'eccezione personalizzata e impedire l'eliminazione dell'ordine.

7. **Restituzione prodotti**:
   - Quando un ordine viene annullato, i prodotti associati devono essere restituiti all'inventario. Ogni volta che un ordine viene cancellato, il sistema deve incrementare la quantità disponibile di ciascun prodotto in base alla quantità presente nell'ordine.

8. **Verifica di ordini già annullati**:
   - Se si tenta di annullare un ordine che è già stato annullato, il sistema deve generare un messaggio di errore indicando che l'ordine è già stato processato.

L'applicazione deve gestire questi controlli in modo robusto e garantire che tutti gli errori relativi alle logiche di business vengano gestiti e riportati chiaramente all'utente tramite un sistema di gestione delle eccezioni centralizzato.

### **Obiettivi:**

1. **Creazione e gestione degli ordini**:
   - Implementare l'API REST per gestire le operazioni CRUD sugli ordini e i prodotti, rispettando le logiche di business descritte.
   
2. **Verifica della disponibilità dei prodotti**:
   - Implementare il controllo che, durante la creazione di un ordine, verifichi che i prodotti associati abbiano disponibilità sufficiente. Se i prodotti non sono disponibili, l'ordine deve essere rifiutato con un messaggio di errore appropriato.

3. **Controllo del totale dell'ordine**:
   - Implementare la verifica che impedisce la creazione di un ordine con un totale superiore a 1000 EUR, lanciando un'eccezione custom in caso di superamento di questa soglia.

4. **Calcolo e aggiornamento automatico del totale**:
   - Assicurarsi che il totale dell'ordine venga sempre calcolato correttamente durante la creazione o l'aggiornamento dell'ordine, in base al prezzo e alla quantità dei prodotti inclusi.

5. **Impostazione di un limite sui prodotti per ordine**:
   - Implementare la logica che impedisce di creare ordini con più di 10 prodotti, rifiutando l'ordine se questo limite viene superato.

6. **Gestione dello stato dell'ordine**:
   - Implementare la logica che permette l'annullamento di un ordine solo se è nello stato `PENDING`. Se l'ordine è già `COMPLETATO` o `ANNULLATO`, il sistema deve bloccare l'operazione e restituire un messaggio di errore.

7. **Blocco della cancellazione di ordini completati**:
   - Implementare la logica che impedisce la cancellazione di un ordine nello stato `COMPLETATO`, lanciando un'eccezione custom.

8. **Gestione della restituzione dei prodotti**:
   - Assicurarsi che, quando un ordine viene annullato, i prodotti associati vengano restituiti all'inventario, incrementando la quantità disponibile.

9. **Gestione centralizzata degli errori**:
   - Utilizzare un `@ControllerAdvice` per gestire gli errori relativi alle logiche di business e restituire messaggi di errore chiari e strutturati, con eccezioni personalizzate (custom exceptions).

10. **Test e copertura dei metodi**:
    - Scrivere test unitari per tutti i metodi del servizio, utilizzando strumenti come JUnit e Mockito per verificare le logiche di business e garantire una copertura adeguata del codice.
