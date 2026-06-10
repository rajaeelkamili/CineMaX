# VHDL — Examens ENSAJ ISIC

Module VHDL | ENSA El Jadida | Xilinx ISE 9.2i  
Réalisé par : **Rajae El Kamili**

---

## Structure du dépôt

```
VHDL/
├── Examen_2024/
│   ├── Ex1_RS_FlipFlop/          # Bascule RS asynchrone
│   ├── Ex2_Compteur3Bit/         # Compteur binaire 3 bits
│   └── Ex3_Jeu_Quiz/             # Jeu buzzers 3 participants
├── Examen_2025/
│   ├── Ex1_D_FF_AsyncReset/      # D FlipFlop reset asynchrone
│   ├── Ex2_ALU_4bits/            # ALU 4 bits (add/sub/and/or)
│   └── Ex3_Feu_Tricolore/        # Feu tricolore 2 routes
└── Systeme_Telecom_Manchester_Differentiel/
    └── Manchester_Diff_Encoder   # Encodeur Manchester Differentiel IEEE 802.3
```

Chaque dossier contient : `<module>.vhd` (circuit) + `tb_<module>.vhd` (testbench).

---

## Examen 2024

### Ex1 — RS FlipFlop (Analyse)
Bascule RS **sans horloge**, asynchrone. R prioritaire sur S.

| R | S | Q      |
|---|---|--------|
| 0 | 0 | Q (mém)|
| 0 | 1 | 1      |
| 1 | 0 | 0      |
| 1 | 1 | 0 (R prioritaire) |

### Ex2 — Compteur 3 bits (Analyse)
Compteur binaire ascendant synchrone, reset asynchrone actif haut.  
Cycle : `000 → 001 → ... → 111 → 000`

### Ex3 — Jeu Quiz (Synthèse)
3 participants, 3 boutons, 3 lampes.  
- La lampe s'allume uniquement pour le **premier** appui.  
- Les autres boutons sont bloqués jusqu'au Reset animateur.  
- Implémenté avec bascules SR + logique de verrouillage.

---

## Examen 2025

### Ex1 — D FlipFlop reset asynchrone (Analyse)
RST_N actif **bas**. Sur front montant CLK : `Q <= D`.  
Reset asynchrone : n'attend pas l'horloge.

### Ex2 — ALU 4 bits (Analyse)
| SEL | Opération |
|-----|-----------|
| 00  | A + B     |
| 01  | A - B     |
| 10  | A AND B   |
| 11  | A OR B    |

### Ex3 — Feu Tricolore 2 routes (Synthèse)
CLK = 1 Hz. Cycle de 20 secondes :

| Etat   | Route 1 | Route 2 | Durée |
|--------|---------|---------|-------|
| ROUGE  | Rouge   | Vert    | 10s   |
| VERT   | Vert    | Rouge   | 7s    |
| ORANGE | Orange  | Rouge   | 3s    |

FSM 3 états + compteur de secondes (0..19).

---

## Système Télécom — Manchester Différentiel

**Standard IEEE 802.3 (Ethernet 10BASE-T)**

### Principe
L'encodage Manchester Différentiel permet la transmission série **self-clocking** : l'horloge est embarquée dans les données, un seul fil suffit.

**Règle :**
- Bit `1` → transition au **début** de la période + transition au milieu
- Bit `0` → **pas** de transition au début + transition au milieu (toujours)

La transition du milieu est **toujours présente** → le récepteur se synchronise sans horloge séparée.

### Architecture
- FSM 2 états : `HALF1` (1ère demi-période) / `HALF2` (2ème demi-période)
- CLK = 2× la fréquence des données
- Signal interne `level` mémorise le niveau courant

### Ports
| Port    | Direction | Description                     |
|---------|-----------|---------------------------------|
| CLK     | in        | Horloge 2× baud rate            |
| RST     | in        | Reset asynchrone actif haut     |
| D_IN    | in        | Donnée série entrante           |
| LOAD    | in        | Autorisation capture D_IN       |
| ENC_OUT | out       | Signal Manchester encodé        |
| VALID   | out       | '1' quand sortie valide         |

---

## Utilisation (Xilinx ISE 9.2i)

1. Créer un nouveau projet ISE, famille `Spartan3`
2. Ajouter le fichier `.vhd` du circuit
3. Ajouter le fichier `tb_*.vhd` comme simulation source
4. Lancer **Simulate Behavioral Model** → ISim
5. Ajouter tous les signaux et lancer sur 500 ns minimum
