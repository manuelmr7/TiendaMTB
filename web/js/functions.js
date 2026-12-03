// ---------- Validación del formulario de registro ----------
let userRegisterForm = document.getElementById("userRegisterForm");
if (userRegisterForm) {
    userRegisterForm.addEventListener("submit", checkUserRegisterForm);
}

function checkUserRegisterForm(event) {
    let ok = true;
    let errorName = document.getElementById("nameError");
    let errorEmail = document.getElementById("emailError");
    let errorPwd1 = document.getElementById("pwd1Error");
    let errorPwd2 = document.getElementById("pwd2Error");
    let name = document.getElementById("name");
    let email = document.getElementById("emailRegister");
    let pwd1 = document.getElementById("pwd1");
    let pwd2 = document.getElementById("pwd2");
    let emailRegEx = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

    if (name.value.trim().length === 0) {
        errorName.textContent = "El nombre es obligatorio, inserta un nombre.";
        name.setAttribute("class", "form-control error");
        event.preventDefault();
        ok = false;
    } else {
        name.setAttribute("class", "form-control ok");
        errorName.textContent = "";
    }

    if (email.value.length === 0) {
        errorEmail.textContent = "El email es obligatorio, inserta un email.";
        email.setAttribute("class", "form-control error");
        event.preventDefault();
        ok = false;
    } else if (!emailRegEx.test(email.value)) {
        errorEmail.textContent = "Email incorrecto, inserta un email válido.";
        email.setAttribute("class", "form-control error");
        event.preventDefault();
        ok = false;
    } else {
        email.setAttribute("class", "form-control ok");
        errorEmail.textContent = "";
    }

    if (pwd1.value.length < 8) {
        errorPwd1.textContent = "Debes introducir una contraseña de al menos 8 caracteres.";
        pwd1.setAttribute("class", "form-control error");
        event.preventDefault();
        ok = false;
    } else {
        pwd1.setAttribute("class", "form-control ok");
        errorPwd1.textContent = "";
    }

    if (pwd2.value.length < 8) {
        errorPwd2.textContent = "Debes introducir una contraseña de al menos 8 caracteres.";
        pwd2.setAttribute("class", "form-control error");
        event.preventDefault();
        ok = false;
    } else if (pwd1.value !== pwd2.value) {
        errorPwd2.textContent = "Las contraseñas no coindicen.";
        pwd2.setAttribute("class", "form-control error");
        event.preventDefault();
        ok = false;
    } else {
        pwd2.setAttribute("class", "form-control ok");
        errorPwd2.textContent = "";
    }

    return ok;
}

// ---------- Confirmación antes de borrar (formularios con class="js-confirm") ----------
document.querySelectorAll("form.js-confirm").forEach(function (form) {
    form.addEventListener("submit", function (event) {
        if (!confirm(form.dataset.confirm)) {
            event.preventDefault();
        }
    });
});

// ---------- Fetch: comprobar si el email ya está en uso ----------
// Se busca el campo del email; solo existe en la página de registro
let emailRegister = document.getElementById("emailRegister");
if (emailRegister) {
    // "change": se dispara cuando el usuario cambia el valor y sale del campo
    emailRegister.addEventListener("change", emailDuplicadoFetch);
}

// async permite usar await dentro de la función y hace que devuelva una promesa
async function emailDuplicadoFetch() {
    let email = document.getElementById("emailRegister");  // el input del email
    let duplicado = document.getElementById("emailInUse"); // el div donde sale el aviso
    duplicado.textContent = "";   // se borra el mensaje anterior

    // Si el formato no es válido, no se pregunta al servidor
    let emailRegEx = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegEx.test(email.value)) {
        return; // sale de la función y no hace la petición
    }

    // try/catch: si falla la red o el servidor, la página no se rompe
    try {
        // URLSearchParams crea el cuerpo con la codificación del formulario y el servlet lee con request.getParameter("email")
        let datos = new URLSearchParams({email: email.value});
        // await: la función espera la respuesta sin bloquear el navegador
        // fetch devuelve un objeto Response con el estado y las cabeceras
        let response = await fetch(email.dataset.url, {//lee el atributo data-url del input, que la JSP rellenó con
            //${pageContext.request.contextPath}/checkemail. Así llega al js (/tienda/checkemail)
            method: "POST", //Aseguramos que los datos vayan en el cuerpo y no en la URL
            body: datos //Contenido de la petición (los emails)
        });

        // fetch no falla con un 400 o un 500, por eso se comprueba response.ok
        if (response.ok) {   // si el estado HTTP es 200-299
            let respuesta = await response.text(); //lee el cuerpo como texto y es asíncrono, por eso lleva await
            // Se crea el aviso (un <span>), todavía no se ve en la página
            let span = document.createElement("span");
            // El servlet responde "Ok" si el email está libre; si no, un mensaje de error
            if (respuesta.includes("Ok")) {
                span.setAttribute("class", "text-success"); // verde de Bootstrap
                span.textContent = "Email disponible";
            } else {
                span.setAttribute("class", "text-danger"); // rojo de Bootstrap
                span.textContent = respuesta; // textContent escribe texto, nunca HTML (evita XSS)
            }
            // Ahora sí aparece: se añade el aviso dentro del div
            duplicado.appendChild(span);
        } else {
            // El servidor respondió con un error (por ejemplo, 400 si el email no es válido)
            console.log("Error al comprobar el email");
        }
    } catch (error) {
        // Error de red o de JavaScript: el usuario puede seguir registrándose
        // porque el servidor vuelve a validar al enviar el formulario
        console.log("No se ha podido comprobar el email", error);
    }
}