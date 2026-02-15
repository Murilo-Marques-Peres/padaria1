package com.example.bakeryv21;

public class InfoBakery {
    private String nome;
    private String info;

    public InfoBakery(String nome, String info){
        this.nome = nome;
        this.info = info;
    }
    public String getNome(){
        return nome;
    }
    public void setNome(){
        this.nome = nome;
    }
    public String getInfo(){
        return info;
    }
    public void setInfo(){
        this.info = info;
    }
}