package bandeau;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

class ScenarioElement {
    Effect effect;
    int repeats;

    ScenarioElement(Effect e, int r) {
        effect = e;
        repeats = r;
    }
}

public class Scenario {

    // Liste thread-safe pour éviter ConcurrentModificationException
    private final List<ScenarioElement> myElements = new CopyOnWriteArrayList<>();

    /**
     * Ajouter un effet au scénario (avant ou pendant l'exécution)
     */
    public synchronized void addEffect(Effect e, int repeats) {
        myElements.add(new ScenarioElement(e, repeats));
    }

    /**
     * Jouer ce scénario sur un bandeau
     */
    public void playOn(Bandeau b) {
        Thread t = new Thread(() -> {
            playOnInternal(b);
        });
        t.start();
    }

    /**
     * Méthode interne qui exécute tous les effets du scénario
     */
    private void playOnInternal(Bandeau b) {
        synchronized (b) { // un seul scénario à la fois sur ce bandeau
            for (ScenarioElement element : myElements) {
                for (int i = 0; i < element.repeats; i++) {
                    element.effect.playOn(b);
                }
            }
        }
    }
}
