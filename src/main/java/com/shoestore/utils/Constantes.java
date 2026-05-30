package com.shoestore.utils;

public class Constantes {

    private Constantes() {}

    // Rutas de archivos JSON
    public static final String ARCHIVO_PRODUCTOS  = "data/productos.json";
    public static final String ARCHIVO_USUARIOS   = "data/usuarios.json";
    public static final String ARCHIVO_PEDIDOS    = "data/pedidos.json";

    // Categorías de productos
    public static final String CAT_ZAPATOS        = "Zapatos";
    public static final String CAT_ROPA           = "Ropa";

    // Roles de usuario
    public static final String SUPER_ADMIN_EMAIL = "admin@shoestore.com";
    public static final String ROL_ADMIN          = "ADMIN";
    public static final String ROL_CLIENTE        = "CLIENTE";

    // Mensajes de validación
    public static final String MSG_CAMPO_VACIO    = "Este campo no puede estar vacío.";
    public static final String MSG_EMAIL_INVALIDO = "El correo electrónico no es válido.";
    public static final String MSG_LOGIN_FALLIDO  = "Correo o contraseña incorrectos.";
    public static final String MSG_STOCK_AGOTADO  = "Producto sin stock disponible.";

}