/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author robbe
 */
public abstract class  User {
    private final int idUser;
    private final String username;
    private boolean aktif = true;

    protected User(int idUser, String username) {
        this.idUser = idUser;
        this.username = username;
    }

    public int getIdUser() {
        return idUser;
    }

    public String getUsername() {
        return username;
    }
    
    public boolean isAktif() {
        return aktif;
    }
    
    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    public abstract String getRole();
}
