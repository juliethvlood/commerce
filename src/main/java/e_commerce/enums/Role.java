package e_commerce.enums;

/**
 * Enumeración que define los roles de usuario disponibles en el sistema de comercio
 * electrónico. Los roles determinan los permisos y el nivel de acceso que cada usuario
 * tiene sobre los recursos de la aplicación. La aplicación reconoce dos roles: "administrator",
 * que tiene permisos para crear y gestionar usuarios, productos y listas de deseos; y "cliente",
 * que puede gestionar sus propias listas de deseos y consultar productos. Los roles se
 * almacenan en la base de datos como cadenas de texto mediante @Enumerated(EnumType.STRING)
 * en la entidad Users, lo que garantiza que los valores sean legibles y resistentes a
 * cambios en el orden de la enumeración. La validación del rol ocurre en AuthService.register()
 * mediante Role.valueOf(), que lanza una excepción si el valor proporcionado no coincide
 * exactamente con alguna de las constantes definidas aquí (ignorando mayúsculas/minúsculas).
 */
public enum Role {
    administrator,
    cliente
}
