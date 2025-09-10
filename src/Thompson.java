/*
    Thompson.java

        Transformer les expressions régulières vers des Automates Finis
        Non Déterministes.

        Syntaxe des opérateurs :
                '|' pour l'union (priorité la plus basse)
                '.' pour représenter la concaténation (priorité moyenne)
                '*' pour l'itération (priorité la plus élevée)
                '(' et ')' pour contrôler la précédence des opérateurs
*/

import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.Stack;

public class Thompson{
    /*
        Trans - objet consitué de 3 éléments pour représenter les transitions
                (état de départ, symbole de transition, état d'arrivée)
    */
    public static class Trans{
        public int state_from, state_to;
        public char trans_symbol;

        public Trans(int v1, int v2, char sym){
            this.state_from = v1;
            this.state_to = v2;
            this.trans_symbol = sym;
        }
    }

    /*
        NFA -  Classe qui sert à représenter notre Automate
    */
    public static class NFA{
        public ArrayList <Integer> states;
        public ArrayList <Trans> transitions;
        public int final_state;

        public NFA(){
            this.states = new ArrayList <Integer> ();
            this.transitions = new ArrayList <Trans> ();
            this.final_state = 0;
        }
        public NFA(int size){
            this.states = new ArrayList <Integer> ();
            this.transitions = new ArrayList <Trans> ();
            this.final_state = 0;
            this.setStateSize(size);
        }
        public NFA(char c){
            this.states = new ArrayList<Integer> ();
            this.transitions = new ArrayList <Trans> ();
            this.setStateSize(2);
            this.final_state = 1;
            this.transitions.add(new Trans(0, 1, c));
        }

        public void setStateSize(int size){
            for (int i = 0; i < size; i++)
                this.states.add(i);
        }

        public void display(){
            for (Trans t: transitions){
                System.out.println("("+ t.state_from +", "+ t.trans_symbol +
                        ", "+ t.state_to +")");
            }
        }

        public String generateDotFile() {
            StringBuilder dot = new StringBuilder();
            dot.append("digraph NFA {\n");

            // Ajouter les transitions
            for (Trans t : transitions) {
                dot.append("\t").append(t.state_from).append(" -> ")
                        .append(t.state_to).append(" [label=\"").append(t.trans_symbol)
                        .append("\"];\n");
            }

            // Ajouter un noeud pour représenter l'état initial
            dot.append("\tstart [shape=none,label=\"\",width=0,height=0];\n");

            // Ajouter une flêche pointant vers l'état initial
            dot.append("\tstart -> 0 [dir=forward];\n");

            // L'état final sera représenté par deux cercles
            int finalState = transitions.get(transitions.size() - 1).state_to;
            dot.append("\t").append(finalState).append(" [shape=doublecircle];\n");

            // Cette commande permet de dessiner de façon horizentale et non pas verticale
            dot.append("\trankdir=LR;\n");

            dot.append("}\n");
            return dot.toString();
        }

        public void saveDotFile(String filePath) {
            try {
                FileWriter writer = new FileWriter(filePath);
                writer.write(generateDotFile());
                writer.close();
            } catch (IOException e) {
                System.out.println("Erreur lors de la création du fichier .DOT .");
                e.printStackTrace();
            }
        }

        public static void convertDotToPng(String dotFilePath, String pngOutputPath) {
            try {
                ProcessBuilder builder = new ProcessBuilder("dot", "-Tpng", dotFilePath, "-o", pngOutputPath);
                Process process = builder.start();
                process.waitFor();
                System.out.println("\nUn fichier sous le nom de: " + pngOutputPath+" a été créé dans le même répertoire de travail, consultez le si vous voulez visualiser graphiquement l'automate");
            } catch (IOException | InterruptedException e) {
                System.out.println("Erreur: Conversion échouée.");
                e.printStackTrace();
            }
        }

    }

    /*
        kleene() - Opérateur d'expression régulière de plus haute priorité. Algorithme de Thompson pour l'étoile de Kleene.
    */
    public static NFA kleene(NFA n){
        NFA result = new NFA(n.states.size()+2);
        result.transitions.add(new Trans(0, 1, 'ε')); // new trans for q0

        // Recopier les transistions existantes
        for (Trans t: n.transitions){
            result.transitions.add(new Trans(t.state_from + 1,
                    t.state_to + 1, t.trans_symbol));
        }

        // Ajouter une transistion spontanée de l'état final de l'automate 'n' vers un nouveau état final
        result.transitions.add(new Trans(n.states.size(),
                n.states.size() + 1, 'ε'));

        // Reboucler de l'état final de n à l'état initial de n.
        result.transitions.add(new Trans(n.states.size(), 1, 'ε'));

        // Ajouter une transistion spontanée du nouveau état initial vers le nouveau état final
        result.transitions.add(new Trans(0, n.states.size() + 1, 'ε'));

        result.final_state = n.states.size() + 1;
        return result;
    }

    /*
        concat() - Algorithme de thompson pour concaténer deux automates
    */
    public static NFA concat(NFA n, NFA m){
        m.states.remove(0); /* Supprimer l'état initial de m */

        // Copier les transitions de l'automate NFA m vers n et gérer la connexion entre n & m
        for (Trans t: m.transitions){
            n.transitions.add(new Trans(t.state_from + n.states.size()-1,
                    t.state_to + n.states.size() - 1, t.trans_symbol));
        }

        // Prendre m et le combiner à n après avoir effacé l'état initial de m
        for (Integer s: m.states){
            n.states.add(s + n.states.size() + 1);
        }

        n.final_state = n.states.size() + m.states.size() - 2;
        return n;
    }

    /*
        union() - Algorithme de Thompson pour l'Union de deux automates
    */
    public static NFA union(NFA n, NFA m){
        NFA result = new NFA(n.states.size() + m.states.size() + 2);

        // Ajouter une transistion spontanée du nouveau état initial vers l'état initial de n
        result.transitions.add(new Trans(0, 1, 'ε'));

        // Copier les transistions de n
        for (Trans t: n.transitions){
            result.transitions.add(new Trans(t.state_from + 1,
                    t.state_to + 1, t.trans_symbol));
        }

        // Ajouter une transistion de l'état final n vers le nouveau état final
        result.transitions.add(new Trans(n.states.size(),
                n.states.size() + m.states.size() + 1, 'ε'));

        // Ajouter une transistion spontanée du nouveau état initial vers l'état initial de m
        result.transitions.add(new Trans(0, n.states.size() + 1, 'ε'));

        // Copier les transistions de m
        for (Trans t: m.transitions){
            result.transitions.add(new Trans(t.state_from + n.states.size()
                    + 1, t.state_to + n.states.size() + 1, t.trans_symbol));
        }

        // Ajouter une transistion spontanée de l'état final m vers le nouveau état final
        result.transitions.add(new Trans(m.states.size() + n.states.size(),
                n.states.size() + m.states.size() + 1, 'ε'));

        result.final_state = n.states.size() + m.states.size() + 1;
        return result;
    }

    /*
        Convertir une expression régulière vers sa forme postfixée, vue dans le module ALSDD EN 1CP S2
    */
    public static String regexToPostfix(String infixRegex) {
        StringBuilder postfixRegex = new StringBuilder();
        Stack<Character> operatorStack = new Stack<>();

        for (char c : infixRegex.toCharArray()) {
            if (Character.isLetterOrDigit(c)) {
                postfixRegex.append(c);
            } else if (c == '(') {
                operatorStack.push(c);
            } else if (c == ')') {
                while (!operatorStack.isEmpty() && operatorStack.peek() != '(') {
                    postfixRegex.append(operatorStack.pop());
                }
                operatorStack.pop(); // Pop '('
            } else {
                // Operator
                while (!operatorStack.isEmpty() && getPrecedence(c) <= getPrecedence(operatorStack.peek())) {
                    postfixRegex.append(operatorStack.pop());
                }
                operatorStack.push(c);
            }
        }

        while (!operatorStack.isEmpty()) {
            postfixRegex.append(operatorStack.pop());
        }

        return postfixRegex.toString();
    }

    /*Priorité des opérateurs*/
    public static int getPrecedence(char operator) {
        switch (operator) {
            case '|':
                return 1;
            case '.':
                return 2;
            case '*':
                return 3;
            default:
                return -1;
        }
    }

    /*Vérifier si un caractère est un opérateur (union, concat, itération)*/
    public static boolean isOperator(char ch) {
        return ch == '|' || ch == '.' || ch == '*';
    }

    /*
        compile() - Méthode utilisée pour convertir une expression régulière vers un automate
    */
    public static Thompson.NFA compile(String expression) {

        Stack <Character> operators = new Stack <Character> ();
        Stack <Thompson.NFA> operands = new Stack <Thompson.NFA> ();

        String postfix = Thompson.regexToPostfix(expression);

        char c;

        for (int i =0; i<postfix.length(); i++){

            c = postfix.charAt(i);

            if (!isOperator(c)){
                operands.push(new Thompson.NFA(c));
            }
            else{
                if (c == '*'){
                    Thompson.NFA nfa = operands.pop();
                    operands.push(Thompson.kleene(nfa));
                }else{
                    if (c == '.'){
                        Thompson.NFA nfa1 = operands.pop();
                        Thompson.NFA nfa2 = operands.pop();
                        operands.push(Thompson.concat(nfa2,nfa1));
                    }
                    else{
                        Thompson.NFA nfa1 = operands.pop();
                        Thompson.NFA nfa2 = operands.pop();
                        operands.push(Thompson.union(nfa1,nfa2));
                    }
                }
            }
        }

        return (operands.pop());

    }

    public static void main(String[] args){
        Scanner sc = new Scanner(System.in);
        String line;
        System.out.println("\n***** On vous recommande de télécharger GraphViz afin de visualiser graphiquement l'automate généré *****");
        System.out.println("\nEntrez une expression régulière\n" + "-> ε pour le mot vide "+"\n-> * pour le symbole de l'itération" + "\n-> . pour indiquer la concaténation "+ "\n-> | pour l'union \n");
        line = sc.nextLine();
        NFA nfa_of_input = compile(line);
        System.out.println("\nL'automate d'états finis:");
        System.out.println("->L'état initial est: 0");
        System.out.println("->L'état final est: " + (nfa_of_input.states.size()-1));
        System.out.println("->L'ensemble des instructions:");
        nfa_of_input.display();

        String dotFilePath = "automate.dot";
        nfa_of_input.saveDotFile(dotFilePath);

        String pngOutputPath = "automate.png";

        // Convertir le fichier DOT vers un fichier PNG pour afficher l'automate
        NFA.convertDotToPng(dotFilePath, pngOutputPath);
        sc.close();
    }
}