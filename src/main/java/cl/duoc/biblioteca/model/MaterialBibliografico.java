package cl.duoc.biblioteca.model;

public abstract class MaterialBibliografico {

    private int id;
    private String titulo;
    private int stock;

    protected MaterialBibliografico() {
    }

    protected MaterialBibliografico(int id, String titulo, int stock) {
        this.id = id;
        this.titulo = titulo;
        this.stock = stock;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }
}