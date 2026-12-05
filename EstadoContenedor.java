package programada.model;

/**
 * Guarda los estados que puede tener un contenedor.
 */
public enum EstadoContenedor{
    EN_PATIO("En patio"), DESPACHADO("Despachado");
    private final String texto;
    
    EstadoContenedor(String texto){
        this.texto=texto;
    }
    
    /**
     * Devuelve el nombre del estado.
     * @return nombre del estado
     */
    public String getTexto(){
        return texto;
    }
}