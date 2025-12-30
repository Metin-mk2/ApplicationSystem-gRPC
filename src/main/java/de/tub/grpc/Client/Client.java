package de.tub.grpc.Client;

import de.tub.Assignment2OuterClass;
import io.grpc.Grpc;
import io.grpc.InsecureChannelCredentials;
import io.grpc.ManagedChannel;
import client2server.Client2ServerGrpc;
import client2server.Client2ServerOuterClass;


import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Scanner;

public class Client{

    final static String target = "localhost:8080";
    static ArrayList<Zombie> character = new ArrayList<>();
    static ManagedChannel channel= Grpc.newChannelBuilder(target, InsecureChannelCredentials.create()).build();
    static Client2ServerGrpc.Client2ServerBlockingStub stub = Client2ServerGrpc.newBlockingStub(channel);



    public static void main(String[] args) {
        LinkedHashSet<Assignment2OuterClass.ZombieApocalypseAbility> c1 = new LinkedHashSet<>();
        c1.add(Assignment2OuterClass.ZombieApocalypseAbility.IMPERSONATE_ZOMBIES);
        c1.add(Assignment2OuterClass.ZombieApocalypseAbility.AWESOME_ZOMBIE_DANCE_MOVES);
        character.add(new Zombie("Tech",3,c1));


        LinkedHashSet<Assignment2OuterClass.ZombieApocalypseAbility> c2 = new LinkedHashSet<>();
        c2.add(Assignment2OuterClass.ZombieApocalypseAbility.FAST_RUNNER);
        character.add(new Zombie("Echo",4,c2));

        LinkedHashSet<Assignment2OuterClass.ZombieApocalypseAbility> c3 = new LinkedHashSet<>();
        c3.add(Assignment2OuterClass.ZombieApocalypseAbility.IMMUNE_TO_BITES);
        c3.add(Assignment2OuterClass.ZombieApocalypseAbility.AWESOME_ZOMBIE_DANCE_MOVES);
        c3.add(Assignment2OuterClass.ZombieApocalypseAbility.IMPERSONATE_ZOMBIES);
        character.add(new Zombie("Wrecker",10,c3));


        System.out.println("Willkommen zur Simulation einer Zombieapokalypse! \n" +
                "Du kannst Dir hier deine eigene Armee von Truppen unterschiedlichster Stärke und mit verschiedenen Fähigkeiten aufbauen.\n" +
                "Stärke deine Truppen und du erhälst neue Fähigkeiten. Jede Fähigkeit ist erst ab einer gewissen Stärke erhaltbar:\n" +
                "   Ab Stärke 3: Zombies imitieren\n" +
                "   Ab Stärke 5: Schneller Laufen\n" +
                "   Ab Stärke 7: Immun gegen Bisse\n" +
                "   Ab Stärke 10: AWESOME ZOMBIE DANCE MOVES!!!\n" +
                "Was möchtest du als erstes machen?\n");
        homepage();
    }


    public static void homepage(){
        System.out.println("1. Neuen Charakter erstellen\n" +
                "2. Fähigkeit erlernen\n" +
                "3. Kraft erhöhen\n" +
                "4. Alle Charaktere anzeigen");
        int input = new Scanner(System.in).nextInt();

        switch (input){
            case 1-> createCharacter();
            case 2 -> learnAbility();
            case 3 -> improveStrength();
            case 4 -> {
                showAllCharacter();
                homepage();
            }
            default -> homepage();
        }
    }

    public static void createCharacter(){
        System.out.println("Wie heißt dein Charakter?");
        String name = new Scanner(System.in).next();

        LinkedHashSet<Assignment2OuterClass.ZombieApocalypseAbility> abilities =abilities(new LinkedHashSet<>());

        System.out.println("Wie stark ist dein Charakter von 1-10?");
        int strength = new Scanner(System.in).nextInt();
        while (strength<1 || strength>10){
            System.out.println("Bitte nur sinnvolle Angaben machen.\n" +
                    "Wie stark ist dein Charakter von 1-10?");
            strength = new Scanner(System.in).nextInt();
        }


        Client2ServerOuterClass.CreateCharacterRequest.Builder request = Client2ServerOuterClass.CreateCharacterRequest.newBuilder()
                .setName(name)
                .setStrength(strength);

        for (Assignment2OuterClass.ZombieApocalypseAbility current : abilities){
            request.addAbilities(Client2ServerOuterClass.ZombieApocalypseAbility.valueOf(current.name()));
        }

        Client2ServerOuterClass.CreateCharacterResponse response = stub.serverCall(request.build());
        System.out.println("Deine Evaluation: "+response.getEvaluation());
        System.out.println("Total Points: "+response.getPointsTotal());
        character.add(new Zombie(name,strength,abilities));

        System.out.println(name + "wurde deiner Truppe hinzugefügt!");

        homepage();
    }


    public static LinkedHashSet<Assignment2OuterClass.ZombieApocalypseAbility> abilities(LinkedHashSet<Assignment2OuterClass.ZombieApocalypseAbility> abilities){
        System.out.println("Über welche Fähigkeiten möchtest du verfügen? (Gib den Index an)");
        for (int current=0; current< Assignment2OuterClass.ZombieApocalypseAbility.values().length; current++){
            System.out.println(current+1 +". "+ Assignment2OuterClass.ZombieApocalypseAbility.values()[current]);
        }
        System.out.println("6. Keine Fähigkeit");
        int abilityIndex = new Scanner(System.in).nextInt();
        if (abilityIndex>0&&abilityIndex<6){
            Assignment2OuterClass.ZombieApocalypseAbility ability = Assignment2OuterClass.ZombieApocalypseAbility.values()[abilityIndex-1];
            if (abilities.contains(ability)){
                System.out.println("Fähigkeit bereits vorhanden");
            }else {
                abilities.add(ability);
                System.out.println(ability.name() +" wurde hinzugefügt!");
            }

            System.out.println("Möchtest du noch eine Fähigkeit ausrüsten? \n 1. Ja \n 2. Nein");
            int nochEineFaehigkeit = new Scanner(System.in).nextInt();
            if (nochEineFaehigkeit == 1){
                abilities(abilities);
            }
        }


        return abilities;

    }
    public static void learnAbility(){
        System.out.println("Welche Truppe soll eine neue Fähigkeit erlernen?");
        showAllCharacter();
        int input = new Scanner(System.in).nextInt();
        Zombie chosen = character.get(input-1);

        System.out.println("Möchtest du dass "+chosen.getName() +" eine neue Fähigkeit erlernt?\n" +
                "1. Ja\n" +
                "2. Nein");
        int learn = new Scanner(System.in).nextInt();
        switch (learn){
            case 1 -> {
                System.out.println("Welche Fähigkeit möchten Sie erlernen:\n" +
                        "1.   Ab Stärke 3: Zombies imitieren\n" +
                        "2.   Ab Stärke 5: Schneller Laufen\n" +
                        "3.   Ab Stärke 7: Immun gegen Bisse\n" +
                        "4.   Ab Stärke 10: AWESOME ZOMBIE DANCE MOVES!!!");
                int abilityIndex = new Scanner(System.in).nextInt();
                Client2ServerOuterClass.ZombieApocalypseAbility ability;
                switch (abilityIndex){
                    case 1 -> ability= Client2ServerOuterClass.ZombieApocalypseAbility.IMPERSONATE_ZOMBIES;
                    case 2 -> ability= Client2ServerOuterClass.ZombieApocalypseAbility.FAST_RUNNER;
                    case 3 -> ability = Client2ServerOuterClass.ZombieApocalypseAbility.IMMUNE_TO_BITES;
                    case 4 -> ability= Client2ServerOuterClass.ZombieApocalypseAbility.AWESOME_ZOMBIE_DANCE_MOVES;
                    default -> ability=null;
                }


                Client2ServerOuterClass.LearnAbilityRequest.Builder request = Client2ServerOuterClass.LearnAbilityRequest.newBuilder()
                        .setStrength(chosen.strength)
                        .setNewAbility(ability);

                for (Assignment2OuterClass.ZombieApocalypseAbility current: chosen.getAbilities()){
                    request.addCurrentAbilities(Client2ServerOuterClass.ZombieApocalypseAbility.valueOf(current.getNumber()));
                }

                Client2ServerOuterClass.LearnAbilityResponse response = stub.learnAbility(request.build());


                if (response.getNewAbilityLearned()){
                    chosen.abilities.add(Assignment2OuterClass.ZombieApocalypseAbility.valueOf(request.getNewAbilityValue()));

                    System.out.println("Alles Gute! "+ chosen.name+ " hat die neue Fähigkeit "+request.getNewAbility().name() + " erfolgreich erlernt.\n" +
                            "Totalpoints: "+response.getPointsTotal() +"\n" +
                            "Fähigkeiten: "+response.getAbilityList());

                }else {System.out.println(chosen.getName()+" ist nicht stark genug um die Fähigkeit "+ request.getNewAbility().name()+ " zu erlernen!\n" +
                        "Benötigte Stärke: "+level(request.getNewAbility())+"\n" +
                        "Vorhandene Stärke: "+chosen.strength);}


                homepage();

            }
            default -> homepage();
        }

    }

    public static void showAllCharacter(){
        System.out.println("Deine Truppe:");
        int counter =1;
        for (Zombie current: character){
            System.out.println(counter+". "+current.name + ", Stärke: "+current.strength + ", Fähigkeiten: "+current.abilities);
            counter++;
        }
        System.out.println();

    }

    public static void improveStrength(){
        System.out.println("Welche Truppe soll stärker werden?");
        showAllCharacter();
        int input = new Scanner(System.in).nextInt();


        Zombie chosen = character.get(input-1);
        int oldStrength= chosen.strength;

        Client2ServerOuterClass.StrengthVerbessernRequest.Builder request = Client2ServerOuterClass.StrengthVerbessernRequest.newBuilder()
                .setCurrentStrength(chosen.strength);

        for (Assignment2OuterClass.ZombieApocalypseAbility current: chosen.getAbilities()){
            request.addCurrentAbilities(Client2ServerOuterClass.ZombieApocalypseAbility.valueOf(current.getNumber()));
        }

        Client2ServerOuterClass.StrengthVerbessernResponse response = stub.strengthVerbessern(request.build());

        chosen.setStrength(response.getNewStrength());

        System.out.println("Die Stärke von "+ chosen.name +" wurde von "+oldStrength +" auf "+ response.getNewStrength()+ " verbessert!\n" +
                "Deine Punkte liegen nun bei: "+ response.getPointsTotal() +"\n" +
                "Wahrscheinlichkeit 1 Jahr zu überleben: "+response.getProbabilityToSurviveOneYear()+"%\n" +
                "Wahrscheinlichkeit 2 Jahre zu überleben: "+response.getProbabilityToSurviveTwoYears()+"%");

        System.out.println("Empfehlungen: ");
        for (String current: response.getRecommendationList()){
            System.out.print(current);
        }
        System.out.println();

        homepage();
    }


    public static int level(Client2ServerOuterClass.ZombieApocalypseAbility ability){
        int res =0;
        switch (ability){
            case IMPERSONATE_ZOMBIES -> res=3;
            case FAST_RUNNER -> res=5;
            case IMMUNE_TO_BITES -> res=7;
            case AWESOME_ZOMBIE_DANCE_MOVES -> res=10;
        }
        return res;
    }

}
