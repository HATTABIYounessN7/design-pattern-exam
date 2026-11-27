# Rapport de Travaux Pratiques : Réseau de neurones, Design Patterns et Programmation Orientée Aspect

**Encadrant :** Mohamed YOUSSFI  
**Étudiant :** Youness HATTABI

---

## Table des Matières

1. [Introduction](#1-introduction)
2. [Diagramme de classes](#2-diagramme-de-classes)
3. [Implémentation](#3-implémentation)
   - 3.1 [Pattern Strategy : les fonctions d'activation](#31-pattern-strategy--les-fonctions-dactivation)
   - 3.2 [Pattern Adapter : intégration de l'API héritée](#32-pattern-adapter--intégration-de-lapi-héritée)
   - 3.3 [Le modèle : `Neuron`, `Connection` et `Layer`](#33-le-modèle--neuron-connection-et-layer)
   - 3.4 [La classe `NeuralNetwork`](#34-la-classe-neuralnetwork)
   - 3.5 [Pattern State : le cycle de vie du réseau](#35-pattern-state--le-cycle-de-vie-du-réseau)
   - 3.6 [Pattern Observer : le `Dashboard`](#36-pattern-observer--le-dashboard)
   - 3.7 [Sécurité : `SecurityContext` (Singleton) et `Role`](#37-sécurité--securitycontext-singleton-et-role)
   - 3.8 [L'aspect `LoggingAspect`](#38-laspect-loggingaspect)
   - 3.9 [L'aspect `SecurityAspect`](#39-laspect-securityaspect)
   - 3.10 [La classe `Main`](#310-la-classe-main)
4. [Tests et Résultats](#4-tests-et-résultats)
   - 4.1 [Construction du réseau et journalisation](#41-construction-du-réseau-et-journalisation)
   - 4.2 [Refus de `predict()` avant l'entraînement](#42-refus-de-predict-avant-lentraînement)
   - 4.3 [Entraînement, prédiction et tableau de bord](#43-entraînement-prédiction-et-tableau-de-bord)
5. [Pistes d'amélioration](#5-pistes-damélioration)
6. [Conclusion](#6-conclusion)

---

## 1. Introduction

Ce travail consiste à concevoir un **réseau de neurones multicouche** en Java en appliquant plusieurs **patrons de conception** (_Design Patterns_) et en y greffant des préoccupations transversales grâce à la **Programmation Orientée Aspect** (POA) avec **AspectJ**.

Les patrons de conception utilisés sont :

- **Strategy** : le choix de la fonction d'activation (`Identity`, `Sigmoid`, `SoftMax`) est interchangeable ;
- **Adapter** : une fonction d'activation d'une ancienne API (`LegacyTanh`) est rendue compatible avec l'interface moderne ;
- **State** : le comportement du réseau dépend de son état (`CONSTRUCTION`, `TRAINING`, `TRAINED`) ;
- **Observer** : un `Dashboard` est notifié à chaque changement d'état ;
- **Singleton** : le `SecurityContext` conserve l'utilisateur courant et son rôle.

Deux aspects sont tissés **sans modifier le code métier** :

- un aspect de **journalisation** (`LoggingAspect`) qui trace chaque appel de méthode et mesure sa durée ;
- un aspect de **sécurité** (`SecurityAspect`) qui réserve l'entraînement au rôle `ADMIN` et exige une authentification pour la prédiction.

Chaque neurone (hors couche d'entrée) possède en plus un **biais** : la sortie d'un neurone est `f(Σ wᵢ·xᵢ + b)`.
Le projet est organisé comme un projet Maven, avec la racine de packages `hattabi.youness`.

## 2. Diagramme de classes

**Diagramme UML :**

<img src="screenshots/class-diagram.png" alt="Diagramme de classes du réseau de neurones" height="600">

Lecture du diagramme :

- `ActivationFunction` est stéréotypée `<<Strategy>>` et **réalisée** par `Sigmoid`, `Identity`, `SoftMax` et `LegacyActivationAdapter` (flèches pointillées).
- `LegacyActivationAdapter` est stéréotypée `<<Adapter>>` : elle **adapte** l'interface `LegacyActivation` (`<<Adaptee>>`), réalisée par `LegacyTanh`.
- `NeuralNetwork` **compose** une liste de `Layer` (au moins 2). `Layer` **compose** des `Neuron`, et se spécialise en `InputLayer`, `HiddenLayer` et `OutputLayer`.
- Chaque `Neuron` référence une `ActivationFunction`, possède un **biais** (`bias`) et des `Connection` entrantes et sortantes ; chaque `Connection` relie un `Neuron` source à un `Neuron` destination et porte un poids compris entre 0 et 1.
- `NeuralNetwork` référence son `NetworkState` courant (`<<State>>`), réalisé par `ConstructionState`, `TrainingState` et `TrainedState`.
- `NeuralNetwork` référence une liste de `NetworkObserver` (`<<Observer>>`), réalisée par `Dashboard`.
- `LoggingAspect` et `SecurityAspect` sont stéréotypés `<<aspect>>` et sont reliés par des dépendances `<<weaves>>` à `NeuralNetwork`. `SecurityAspect` dépend en plus de `SecurityContext` (`<<Singleton>>`), lui-même associé à `Role`.
- Les classes `ActivationFactory` (`<<Factory>>`) et `NeuralNetworkBuilder` (`<<Builder>>`) figurent dans le bloc « Improvements » du diagramme : elles représentent des **améliorations proposées** (voir section 5).

**Organisation du projet :**

```
neural_network/
├── pom.xml
└── src/main/
    ├── java/hattabi/youness/
    │   ├── Main.java
    │   ├── activation/
    │   │   ├── ActivationFunction.java
    │   │   ├── Identity.java
    │   │   ├── Sigmoid.java
    │   │   ├── SoftMax.java
    │   │   └── legacy/
    │   │       ├── LegacyActivation.java
    │   │       ├── LegacyActivationAdapter.java
    │   │       └── LegacyTanh.java
    │   ├── aspects/
    │   │   ├── LoggingAspect.java
    │   │   └── SecurityAspect.java
    │   ├── core/
    │   │   ├── Connection.java
    │   │   ├── HiddenLayer.java
    │   │   ├── InputLayer.java
    │   │   ├── Layer.java
    │   │   ├── NeuralNetwork.java
    │   │   ├── Neuron.java
    │   │   └── OutputLayer.java
    │   ├── observer/
    │   │   ├── Dashboard.java
    │   │   └── NetworkObserver.java
    │   ├── security/
    │   │   ├── Role.java
    │   │   └── SecurityContext.java
    │   └── state/
    │       ├── ConstructionState.java
    │       ├── NetworkState.java
    │       ├── TrainedState.java
    │       └── TrainingState.java
    └── resources/META-INF/aop.xml
```

---

## 3. Implémentation

### 3.1 Pattern Strategy : les fonctions d'activation

L'interface `ActivationFunction` définit le contrat d'une fonction d'activation. La méthode `activate(double[])` est **par défaut** appliquée élément par élément, ce qui convient à `Sigmoid` ou `Identity`. Elle peut être **redéfinie** lorsque la fonction a besoin de tout le vecteur, comme c'est le cas de `SoftMax`.

```java
package hattabi.youness.activation;

import java.util.Arrays;

public interface ActivationFunction {
    public double activate(double x);

    default double[] activate(double[] xs) {
        return Arrays.stream(xs).map(this::activate).toArray();
    }

    public String name();
}
```

`Sigmoid` et `Identity` sont des implémentations directes :

```java
public class Sigmoid implements ActivationFunction {
    @Override
    public String name() { return "Sigmoid"; }

    @Override
    public double activate(double x) {
        return 1.0 / (1.0 + Math.exp(-x));
    }
}

public class Identity implements ActivationFunction {
    @Override
    public String name() { return "Identity"; }

    @Override
    public double activate(double x) { return x; }
}
```

`SoftMax` transforme un vecteur en distribution de probabilités (somme égale à 1). La version scalaire n'a pas de sens et lève une exception. La soustraction du maximum avant l'exponentielle est une astuce de **stabilité numérique** qui évite les débordements.

```java
public class SoftMax implements ActivationFunction {
    @Override
    public String name() { return "SoftMax"; }

    @Override
    public double activate(double x) {
        throw new UnsupportedOperationException("SoftMax needs a whole vector");
    }

    @Override
    public double[] activate(double[] xs) {
        double max = Arrays.stream(xs).max().orElse(0);
        double[] e = Arrays.stream(xs).map(v -> Math.exp(v - max)).toArray();
        double sum = Arrays.stream(e).sum();
        return Arrays.stream(e).map(v -> v / sum).toArray();
    }
}
```

---

### 3.2 Pattern Adapter : intégration de l'API héritée

Une ancienne bibliothèque expose l'interface `LegacyActivation` avec une méthode `compute`. `LegacyActivationAdapter` **enveloppe** cet objet et l'expose sous la forme d'une `ActivationFunction`, ce qui permet de l'utiliser dans le réseau sans modifier le code hérité.

```java
package hattabi.youness.activation.legacy;

public interface LegacyActivation {
    double compute(double value);
}

public class LegacyTanh implements LegacyActivation {
    @Override
    public double compute(double value) {
        return Math.tanh(value);
    }
}

public class LegacyActivationAdapter implements ActivationFunction {
    private final LegacyActivation legacy;

    public LegacyActivationAdapter(LegacyActivation legacy) {
        this.legacy = legacy;
    }

    @Override
    public String name() {
        return "Legacy: " + legacy.getClass().getSimpleName();
    }

    @Override
    public double activate(double x) {
        return legacy.compute(x);
    }
}
```

---

### 3.3 Le modèle : `Neuron`, `Connection` et `Layer`

**`Connection`** relie deux neurones et porte un poids. Le setter valide que le poids reste dans l'intervalle [0, 1], sinon une `IllegalArgumentException` est levée. Le constructeur passe par ce setter, la validation s'applique donc aussi à la création.

```java
public class Connection {
    private final Neuron source;
    private final Neuron destination;
    private double weight;

    public Connection(Neuron source, Neuron destination, double weight) {
        this.source = source;
        this.destination = destination;
        setWeight(weight);
    }

    public void setWeight(double weight) {
        if (weight < 0 || weight > 1)
            throw new IllegalArgumentException("Weight must be in between 0 and 1");
        this.weight = weight;
    }
    // getters : getSource(), getDestination(), getWeight()
}
```

**`Neuron`** mémorise sa sortie, son **biais**, ses connexions entrantes et sortantes ainsi que sa fonction d'activation. `weightedSum()` calcule la somme pondérée des sorties des neurones sources, **à laquelle on ajoute le biais** : `z = Σ(wᵢ·xᵢ) + b`. Contrairement aux poids, le biais n'est pas borné. Les neurones de la couche d'entrée ne l'utilisent pas.

```java
public class Neuron {
    private double output;
    private double bias;
    private final List<Connection> incoming = new ArrayList<>();
    private final List<Connection> outgoing = new ArrayList<>();
    private final ActivationFunction activation;

    public Neuron(ActivationFunction activation) {
        this.activation = activation;
    }

    public double weightedSum() {
        double s = bias;
        for (Connection c : incoming) {
            s += c.getSource().getOutput() * c.getWeight();
        }
        return s;
    }
    // getters/setters (dont getBias() / setBias()) et addIncoming() / addOutgoing()
}
```

**`Layer`** regroupe des neurones partageant la même fonction d'activation. La méthode `propagate()` calcule d'abord les sommes pondérées de **tous** les neurones, puis applique l'activation **sur le vecteur complet**. C'est ce qui permet à `SoftMax` de fonctionner sur la couche de sortie, tout en restant valable pour les activations scalaires grâce à la méthode par défaut.

```java
public class Layer {
    protected final List<Neuron> neurons = new ArrayList<>();

    public Layer(int size, ActivationFunction activation) {
        for (int i = 0; i < size; i++) {
            neurons.add(new Neuron(activation));
        }
    }

    public void propagate() {
        double[] sums = neurons.stream().mapToDouble(Neuron::weightedSum).toArray();
        double[] out = neurons.get(0).getActivation().activate(sums);
        for (int i = 0; i < neurons.size(); i++) {
            neurons.get(i).setOutput(out[i]);
        }
    }

    public double[] getOutputs() {
        return neurons.stream().mapToDouble(Neuron::getOutput).toArray();
    }
    // getNeurons()
}
```

Les trois sous-classes spécialisent la couche :

- `InputLayer` utilise `Identity`, reçoit les entrées via `setInputs()` (avec vérification de la taille) et sa méthode `propagate()` ne fait rien ;
- `HiddenLayer` et `OutputLayer` ne font que transmettre la fonction d'activation choisie au constructeur parent.

```java
public class InputLayer extends Layer {
    public InputLayer(int size) { super(size, new Identity()); }

    public void setInputs(double[] in) {
        if (in.length != neurons.size())
            throw new IllegalArgumentException("Expected " + neurons.size() + " inputs");
        for (int i = 0; i < in.length; i++)
            neurons.get(i).setOutput(in[i]);
    }

    @Override
    public void propagate() { /* nothing to compute */ }
}
```

---

### 3.4 La classe `NeuralNetwork`

C'est le **contexte** du pattern State et le **sujet** du pattern Observer.

- `connectLayers()` relie chaque neurone d'une couche à tous les neurones de la couche suivante, avec un poids aléatoire, puis attribue un **biais aléatoire** à chaque neurone des couches cachée et de sortie ;
- `train()`, `fit()` et `predict()` **délèguent** à l'état courant ;
- `setState()` change l'état puis **notifie** tous les observateurs avec l'ancien et le nouveau nom d'état ;
- `forward()` injecte les entrées dans la `InputLayer` puis propage couche par couche ;
- `runTraining()` réinitialise les poids **et les biais** de manière aléatoire (il s'agit d'une **simulation** d'entraînement : il n'y a pas de rétropropagation dans cette version).

```java
public class NeuralNetwork {
    private final List<Layer> layers = new ArrayList<>();
    private final List<NetworkObserver> observers = new ArrayList<>();
    private NetworkState state = new ConstructionState();

    public void addLayer(Layer l) { layers.add(l); }

    public void connectLayers() {
        Random rand = new Random();
        for (int i = 0; i < layers.size() - 1; i++) {
            for (Neuron n : layers.get(i).getNeurons()) {
                for (Neuron d : layers.get(i + 1).getNeurons()) {
                    Connection connection = new Connection(n, d, rand.nextDouble());
                    n.addOutgoing(connection);
                    d.addIncoming(connection);
                }
            }
        }
    }

    public void train() { state.train(this); }
    public void fit()   { state.fit(this); }
    public double[] predict(double[] input) { return state.predict(this, input); }

    public void setState(NetworkState newState) {
        String old = state.name();
        this.state = newState;
        observers.forEach(o -> o.onStateChanged(old, newState.name()));
    }

    public double[] forward(double[] input) {
        ((InputLayer) layers.get(0)).setInputs(input);
        for (int i = 1; i < layers.size(); i++)
            layers.get(i).propagate();
        return layers.get(layers.size() - 1).getOutputs();
    }

    public void runTraining() {
        Random rnd = new Random();
        layers.forEach(l -> l.getNeurons()
              .forEach(n -> n.getIncoming().forEach(c -> c.setWeight(rnd.nextDouble()))));
    }
    // getStateName(), addObserver(), removeObserver()
}
```

---

### 3.5 Pattern State : le cycle de vie du réseau

L'interface `NetworkState` fournit pour `train`, `fit` et `predict` un comportement **par défaut qui refuse l'opération** en levant une `IllegalStateException`. Chaque état concret ne redéfinit que les opérations qu'il autorise.

```java
public interface NetworkState {
    default void train(NeuralNetwork n) {
        throw new IllegalStateException("train() not allowed in state " + name());
    }
    default void fit(NeuralNetwork n) {
        throw new IllegalStateException("fit() not allowed in state " + name());
    }
    default double[] predict(NeuralNetwork n, double[] in) {
        throw new IllegalStateException("predict() not allowed in state " + name());
    }
    String name();
}
```

| État           | `train()`                            | `fit()`              | `predict()` |
| -------------- | ------------------------------------ | -------------------- | ----------- |
| `CONSTRUCTION` | autorisé : `TRAINING` puis `TRAINED` | autorisé : `TRAINED` | refusé      |
| `TRAINING`     | refusé                               | refusé               | refusé      |
| `TRAINED`      | refusé                               | refusé               | autorisé    |

```java
public class ConstructionState implements NetworkState {
    @Override public String name() { return "CONSTRUCTION"; }

    @Override
    public void train(NeuralNetwork n) {
        n.setState(new TrainingState());
        n.runTraining();
        n.setState(new TrainedState());
    }

    @Override
    public void fit(NeuralNetwork n) {
        n.setState(new TrainedState());
    }
}

public class TrainingState implements NetworkState {
    @Override public String name() { return "TRAINING"; }
}

public class TrainedState implements NetworkState {
    @Override public String name() { return "TRAINED"; }

    @Override
    public double[] predict(NeuralNetwork n, double[] in) {
        return n.forward(in);
    }
}
```

---

### 3.6 Pattern Observer : le `Dashboard`

`NetworkObserver` est notifié à chaque transition. `Dashboard` affiche la transition et la conserve dans un historique, consultable avec `printStats()`.

```java
public interface NetworkObserver {
    void onStateChanged(String oldState, String newState);
}

public class Dashboard implements NetworkObserver {
    private final List<String> history = new ArrayList<>();

    @Override
    public void onStateChanged(String oldState, String newState) {
        history.add(oldState + " -> " + newState);
        System.out.println("[Dashboard] " + oldState + " -> " + newState);
    }

    public void printStats() {
        System.out.println("[Dashboard] transitions=" + history.size() + " " + history);
    }
}
```

---

### 3.7 Sécurité : `SecurityContext` (Singleton) et `Role`

Le `SecurityContext` est un **Singleton** implémenté avec une `enum` à une seule instance (`INSTANCE`), ce qui garantit l'unicité et la sûreté vis-à-vis des threads et de la sérialisation. Il mémorise l'utilisateur et son rôle.

```java
public enum Role {
    ADMIN, USER
}

public enum SecurityContext {
    INSTANCE;

    private String user;
    private Role role;

    public void login(String user, Role role) { this.user = user; this.role = role; }
    public void logout() { this.user = null; this.role = null; }
    public boolean isAuthenticated() { return user != null; }
    public boolean hasRole(Role r) { return role == r; }
    public String currentUser() { return user; }
}
```

---

### 3.8 L'aspect `LoggingAspect`

Cet aspect trace **chaque appel de méthode** du projet, avec ses arguments et sa durée d'exécution, sans qu'aucune classe ne contienne de code de journalisation.

- Le pointcut `execution(* hattabi.youness..*.*(..))` cible l'exécution de toute méthode de tout sous-package de `hattabi.youness`, et `!within(...)` sert à exclure les aspects eux-mêmes.
- L'advice `@Around` affiche `->` avec la signature et les arguments, mesure le temps avec `System.nanoTime()`, appelle `proceed()`, puis affiche `<-` avec la durée en microsecondes.
- En cas d'exception, il affiche `!!` avec la cause puis **relance** l'exception, afin de ne pas modifier le comportement du programme.

```java
package hattabi.youness.aspects;

import java.util.Arrays;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

@Aspect
public class LoggingAspect {
    @Around("execution(* hattabi.youness..*.*(..)) && !within(hattabi.youness.aspect..*)")
    public Object logAround(ProceedingJoinPoint pjp) throws Throwable {
        String sig = pjp.getSignature().toShortString();
        System.out.println("[LOG] -> " + sig + " args=" + Arrays.toString(pjp.getArgs()));
        long t0 = System.nanoTime();
        try {
            Object result = pjp.proceed();
            System.out.println("[LOG] <- " + sig + " (" + (System.nanoTime() - t0) / 1000 + " µs)");
            return result;
        } catch (Throwable t) {
            System.out.println("[LOG] !! " + sig + " threw " + t);
            throw t;
        }
    }
}
```

---

### 3.9 L'aspect `SecurityAspect`

Cet aspect applique le contrôle d'accès **avant** l'exécution des méthodes sensibles de `NeuralNetwork`, sans que cette classe ne connaisse la sécurité.

- `checkAdmin` s'applique à `train(..)` et `fit(..)` : l'utilisateur doit être authentifié **et** avoir le rôle `ADMIN`, sinon une `SecurityException` est levée ;
- `checkAuthenticated` s'applique à `predict(..)` : une simple authentification suffit.

Comme ces advices s'exécutent avant la méthode, une opération refusée par la sécurité n'atteint jamais l'état du réseau.

```java
package hattabi.youness.aspects;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;

import hattabi.youness.security.Role;
import hattabi.youness.security.SecurityContext;

@Aspect
public class SecurityAspect {

    @Before("execution(* hattabi.youness.core.NeuralNetwork.train(..)) || execution(* hattabi.youness.core.NeuralNetwork.fit(..))")
    public void checkAdmin(JoinPoint jp) {
        SecurityContext ctx = SecurityContext.INSTANCE;
        if (!ctx.isAuthenticated() || !ctx.hasRole(Role.ADMIN))
            throw new SecurityException("ADMIN role required for " + jp.getSignature().getName());
    }

    @Before("execution(* hattabi.youness.core.NeuralNetwork.predict(..))")
    public void checkAuthenticated(JoinPoint jp) {
        if (!SecurityContext.INSTANCE.isAuthenticated())
            throw new SecurityException("Authentication required for predict()");
    }
}
```

---

### 3.10 La classe `Main`

Le scénario de démonstration enchaîne :

1. la connexion en tant qu'`ADMIN` ;
2. la construction d'un réseau **3 – 5 – 2** : une couche d'entrée de 3 neurones, une couche cachée de 5 neurones avec `tanh` (via l'**Adapter**) et une couche de sortie de 2 neurones avec `SoftMax` (**Strategy**) ;
3. l'enregistrement du `Dashboard` comme observateur ;
4. un appel à `predict()` **avant** l'entraînement, qui doit être refusé par le pattern State ;
5. l'entraînement, qui fait passer le réseau de `CONSTRUCTION` à `TRAINING` puis `TRAINED` ;
6. une prédiction valide, dont on vérifie que les deux sorties somment à 1, puis l'affichage des statistiques.

```java
package hattabi.youness;

public class Main {
    public static void main(String[] args) {
        SecurityContext.INSTANCE.login("Youness", Role.ADMIN);

        NeuralNetwork nn = new NeuralNetwork();
        nn.addLayer(new InputLayer(3));
        nn.addLayer(new HiddenLayer(5, new LegacyActivationAdapter(new LegacyTanh()))); // Adapter
        nn.addLayer(new OutputLayer(2, new SoftMax())); // Strategy
        nn.connectLayers();

        Dashboard dash = new Dashboard();
        nn.addObserver(dash); // Observer

        try {
            nn.predict(new double[] { 1, 0, 1 });
        } // State: refused
        catch (IllegalStateException e) {
            System.out.println("Expected: " + e.getMessage());
        }

        nn.train(); // CONSTRUCTION -> TRAINING -> TRAINED
        double[] y = nn.predict(new double[] { 1, 0, 1 });
        System.out.println("y0=" + y[0] + " y1=" + y[1] + " sum=" + (y[0] + y[1]));
        dash.printStats();
    }
}
```

---

## 4. Tests et Résultats

Les tests sont réalisés avec `mvn exec:java` après tissage des aspects. Toutes les lignes préfixées par `[LOG]` proviennent de `LoggingAspect` : elles apparaissent sans qu'aucune classe métier n'ait été modifiée.

### 4.1 Construction du réseau et journalisation

Le début de l'exécution montre :

- `Main.main(..)` : le point d'entrée est lui-même tracé ;
- `SecurityContext.login(..)` avec les arguments `Youness, ADMIN` ;
- plusieurs appels à `Layer.getNeurons()` pendant `connectLayers()` ;
- pour chaque connexion créée : `Connection.setWeight(..)` avec un poids aléatoire compris entre 0 et 1, puis `Neuron.addOutgoing(..)` et `Neuron.addIncoming(..)` ;
- en fin de `connectLayers()`, un appel à `Neuron.setBias(..)` pour chacun des 7 neurones des couches cachée et de sortie (5 + 2).
  Les durées sont affichées en microsecondes, ce qui confirme le fonctionnement de l'advice `@Around`.

**Capture du début de l'exécution :**

<img src="screenshots/nn_run_start.png" alt="Début de l'exécution : login et construction des connexions" height="500">

---

### 4.2 Refus de `predict()` avant l'entraînement

Juste après la construction, le réseau est dans l'état `CONSTRUCTION`. L'appel de `predict()` passe d'abord par `SecurityAspect.checkAuthenticated` (l'utilisateur est connecté), puis est délégué à `ConstructionState`, qui n'autorise pas la prédiction. L'`IllegalStateException` est attrapée par `Main`, qui affiche :

```
Expected: predict() not allowed in state CONSTRUCTION
```

Cet affichage est la conséquence directe du code ; le défilement de la console ne le montre pas sur les captures ci-dessus, car il se situe entre les deux.

---

### 4.3 Entraînement, prédiction et tableau de bord

Après `nn.train()`, le réseau est dans l'état `TRAINED` et la prédiction est autorisée. La capture montre la fin de l'exécution :

- `TrainedState.predict(..)` retourne le résultat de la propagation avant (la durée affichée de l'ordre de 987 015 µs inclut le coût de la journalisation de chaque appel interne) ;
- les sorties valent `y0 = 0.7191...` et `y1 = 0.2808...` avec **`sum = 1.0`**, ce qui valide le comportement de `SoftMax` (distribution de probabilités) ;
- le `Dashboard` indique **2 transitions** : `CONSTRUCTION -> TRAINING` et `TRAINING -> TRAINED`, ce qui valide le pattern Observer ;
- la construction se termine par `BUILD SUCCESS`.

**Capture de la fin de l'exécution :**

<img src="screenshots/nn_run_end.png" alt="Fin de l'exécution : prédiction SoftMax et statistiques du Dashboard" height="400">

Les poids étant tirés au hasard à chaque exécution, les valeurs exactes de `y0` et `y1` changent d'un lancement à l'autre ; seule la somme égale à 1 est garantie.

---

## 5. Pistes d'amélioration

Le diagramme de classes propose trois améliorations complémentaires :

- **`ActivationFactory` (Factory)** : une méthode statique `create(String name)` qui retourne la bonne `ActivationFunction` à partir de son nom, pour éviter les `new` dispersés ;
- **`NeuralNetworkBuilder` (Builder)** : une API fluide (`input(n)`, `hidden(n, act)`, `output(n, act)`, `observer(o)`, `build()`) qui remplace la séquence `addLayer` / `connectLayers` / `addObserver` ;
- **un entraînement réel** : `runTraining()` ne fait que tirer de nouveaux poids aléatoires ; on pourrait le remplacer par une descente de gradient avec rétropropagation.
- **un entraînement du biais** : comme les poids, le biais est aujourd'hui tiré au hasard ; avec une rétropropagation, il serait mis à jour avec `b ← b − η·∂L/∂b`.

## 6. Conclusion

Ce travail a permis de combiner cinq patrons de conception (Strategy, Adapter, State, Observer, Singleton) et la programmation orientée aspect dans un même projet. Les résultats montrent que le réseau 3 – 5 – 2 respecte son cycle de vie (`CONSTRUCTION → TRAINING → TRAINED`), que la sortie `SoftMax` forme bien une distribution de probabilités et que le `Dashboard` est notifié de chaque transition. La journalisation et le contrôle d'accès ont été ajoutés **sans modifier une seule ligne du code métier** : les aspects peuvent être activés, désactivés ou remplacés indépendamment, ce qui améliore la lisibilité, la réutilisabilité et la maintenabilité de l'application.
