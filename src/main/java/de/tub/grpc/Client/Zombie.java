package de.tub.grpc.Client;

import de.tub.Assignment2OuterClass;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.LinkedHashSet;

@AllArgsConstructor
@Getter@Setter
public class Zombie {
    String name;
    int strength;
    LinkedHashSet<Assignment2OuterClass.ZombieApocalypseAbility> abilities;
}
