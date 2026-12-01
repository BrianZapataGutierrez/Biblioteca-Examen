package cl.duoc.biblioteca.model;

public class Libro extends MaterialBibliografico {

    private String autor;
    private String isbn;
    private String categoria;

    public Libro() {
    }

    public Libro(String titulo, String autor, String isbn,
                 String categoria, int stock) {
        this(0, titulo, autor, isbn, categoria, stock);
    }

    public Libro(int id, String titulo, String autor, String isbn,
                 String categoria, int stock) {
        super(id, titulo, stock);
        this.autor = autor;
        this.isbn = isbn;
        this.categoria = categoria;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }
}