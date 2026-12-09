/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author robbe
 */
public class Admin extends User {
     public Admin(int idUser, String username) {
        super(idUser, username);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}
