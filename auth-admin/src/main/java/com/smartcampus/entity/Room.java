package com.smartcampus.entity;
import jakarta.persistence.*;
@Entity @Table(name="salle")
public class Room {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="nom",nullable=false) private String name;
 @Column(name="batiment") private String building;
 @Column(name="capacite",nullable=false) private int capacity;
 @Column(nullable=false) private boolean active=true;
 protected Room() {}
 public Room(String name,String building,int capacity){this.name=name;this.building=building;this.capacity=capacity;}
 public Long getId(){return id;}
 public String getName(){return name;}
 public String getBuilding(){return building;}
 public int getCapacity(){return capacity;}
 public boolean isActive(){return active;}
}
