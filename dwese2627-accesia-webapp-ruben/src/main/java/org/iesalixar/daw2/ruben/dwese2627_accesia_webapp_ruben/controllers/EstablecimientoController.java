package org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.controllers;

import jakarta.validation.Valid;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.EstablecimientoCreateDTO;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.EstablecimientoDTO;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.EstablecimientoDetailDTO;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.EstablecimientoUpdateDTO;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.entities.TipoEstablecimiento;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.exceptions.DuplicateResourceException;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.exceptions.InvalidDataException;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.exceptions.InvalidFileException;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.exceptions.ResourceInUseException;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.exceptions.ResourceNotFoundException;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.services.EstablecimientoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.Locale;

/**
 * Controlador que gestiona el CRUD de establecimientos (listado, detalle, alta, edición y borrado).
 * Usa EstablecimientoService para la lógica y devuelve las vistas de la carpeta views/establecimiento.
 */
@Controller
@RequestMapping("/establecimientos")
public class EstablecimientoController {

    private static final Logger logger = LoggerFactory.getLogger(EstablecimientoController.class);

    /**
     * Sirve para leer los mensajes de los ficheros messages_es y messages_en según el idioma.
     */
    @Autowired
    private MessageSource messageSource;

    /**
     * Servicio con la lógica del CRUD de establecimientos.
     */
    @Autowired
    private EstablecimientoService establecimientoService;

    /**
     * Añade a todas las vistas de este controlador la lista de tipos de establecimiento
     * (DISCOTECA, BAR...) para el desplegable del formulario.
     *
     * @return todos los valores del enum TipoEstablecimiento
     */
    @ModelAttribute("tiposEstablecimiento")
    public TipoEstablecimiento[] tiposEstablecimiento() {
        return TipoEstablecimiento.values();
    }

    /**
     * Muestra el listado de establecimientos paginado y ordenado.
     *
     * @param pageable página, tamaño y ordenación (por defecto 10 por página ordenados por nombre)
     * @param model    modelo para pasar datos a la vista
     * @param locale   idioma actual
     * @param principal usuario que ha iniciado sesión
     * @return la vista del listado de establecimientos
     */
    @GetMapping
    public String listEstablecimientos(
            @PageableDefault(size = 10, sort = "nombre", direction = Sort.Direction.ASC) Pageable pageable,
            Model model,
            Locale locale,
            Principal principal) {

        logger.info("Listando establecimientos page={}, size={}, sort={}",
                pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort());

        try {
            Page<EstablecimientoDTO> paginaEstablecimientos = establecimientoService.list(principal.getName(), pageable);

            logger.info("Se han cargado {} establecimientos en la página {}.",
                    paginaEstablecimientos.getNumberOfElements(), paginaEstablecimientos.getNumber());

            model.addAttribute("page", paginaEstablecimientos);

            // Para mantener la ordenación actual en los enlaces de la vista (sort=campo,asc|desc)
            String sortParam = "nombre,asc";
            if (paginaEstablecimientos.getSort().isSorted()) {
                Sort.Order orden = paginaEstablecimientos.getSort().iterator().next();
                sortParam = orden.getProperty() + "," + orden.getDirection().name().toLowerCase();
            }
            model.addAttribute("sortParam", sortParam);
        } catch (Exception e) {
            logger.error("Error al listar los establecimientos: {}", e.getMessage(), e);
            String errorMessage = messageSource.getMessage("msg.establecimiento-controller.list.error", null, locale);
            model.addAttribute("errorMessage", errorMessage);
        }
        return "views/establecimiento/establecimiento-list";
    }

    /**
     * Muestra el formulario vacío para crear un establecimiento.
     * Por defecto sale marcado como activo y con el aforo público.
     *
     * @param model modelo para pasar datos a la vista
     * @return la vista del formulario
     */
    @GetMapping("/new")
    public String showNewForm(Model model) {
        logger.info("Mostrando formulario para nuevo establecimiento.");
        EstablecimientoCreateDTO establecimientoDTO = new EstablecimientoCreateDTO();
        establecimientoDTO.setActivo(true);
        establecimientoDTO.setAforoPublico(true);
        model.addAttribute("establecimiento", establecimientoDTO);
        return "views/establecimiento/establecimiento-form";
    }

    /**
     * Muestra el formulario de edición con los datos del establecimiento.
     *
     * @param id                 id del establecimiento que se quiere editar
     * @param model              modelo para pasar datos a la vista
     * @param redirectAttributes para enviar mensajes al redirigir
     * @param locale             idioma actual
     * @param principal          usuario que ha iniciado sesión
     * @return la vista del formulario o una redirección al listado si hay error
     */
    @GetMapping("/edit")
    public String showEditForm(@RequestParam("id") Long id,
                               Model model,
                               RedirectAttributes redirectAttributes,
                               Locale locale,
                               Principal principal) {

        logger.info("Mostrando formulario de edición para el establecimiento con ID {}", id);

        try {
            EstablecimientoUpdateDTO establecimientoDTO = establecimientoService.getForEdit(principal.getName(), id);
            model.addAttribute("establecimiento", establecimientoDTO);
            return "views/establecimiento/establecimiento-form";

        } catch (ResourceNotFoundException ex) {
            logger.warn("No se encontró el establecimiento con ID {}", id);
            String msg = messageSource.getMessage("msg.establecimiento-controller.notFound", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            return "redirect:/establecimientos";

        } catch (AccessDeniedException ex) {
            // Es de otro usuario: se deja pasar para que Spring Security muestre el error 403
            logger.warn("Acceso denegado al establecimiento con ID {}", id);
            throw ex;

        } catch (Exception e) {
            logger.error("Error al obtener el establecimiento con ID {}: {}", id, e.getMessage(), e);
            String msg = messageSource.getMessage("msg.establecimiento-controller.edit.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            return "redirect:/establecimientos";
        }
    }

    /**
     * Guarda un establecimiento nuevo.
     * Primero se comprueban las validaciones del DTO, después el servicio comprueba
     * que el nombre tenga alguna letra y que no esté repetido y guarda la imagen si se ha subido.
     *
     * @param establecimientoDTO datos del formulario
     * @param result             errores de validación del formulario
     * @param imagenFile         imagen del establecimiento (opcional)
     * @param redirectAttributes para enviar mensajes al redirigir
     * @param locale             idioma actual
     * @param principal          usuario que ha iniciado sesión
     * @return redirección al listado o la vista del formulario si hay errores
     */
    @PostMapping("/insert")
    public String insertEstablecimiento(@Valid @ModelAttribute("establecimiento") EstablecimientoCreateDTO establecimientoDTO,
                                        BindingResult result,
                                        @RequestParam(value = "imagenFile", required = false) MultipartFile imagenFile,
                                        RedirectAttributes redirectAttributes,
                                        Locale locale,
                                        Principal principal) {

        logger.info("Insertando nuevo establecimiento con nombre {}", establecimientoDTO.getNombre());

        // Si hay errores de validación, se vuelve al formulario para mostrarlos
        if (result.hasErrors()) {
            return "views/establecimiento/establecimiento-form";
        }

        try {
            establecimientoService.create(principal.getName(), establecimientoDTO, imagenFile);
            logger.info("Establecimiento {} insertado con éxito.", establecimientoDTO.getNombre());
            return "redirect:/establecimientos";

        } catch (InvalidDataException ex) {
            // El nombre no tiene ninguna letra: se marca el error en el propio campo del formulario
            logger.warn("Dato no válido: {}", ex.getMessage());
            result.rejectValue("nombre", "msg.establecimiento.nombre.letras");
            return "views/establecimiento/establecimiento-form";

        } catch (DuplicateResourceException ex) {
            // Ya existe uno con ese nombre en esa dirección: se marca el error en el campo nombre
            logger.warn("Ya existe el establecimiento {} en {}.", establecimientoDTO.getNombre(), establecimientoDTO.getDireccion());
            result.rejectValue("nombre", "msg.establecimiento-controller.duplicado");
            return "views/establecimiento/establecimiento-form";

        } catch (InvalidFileException ex) {
            logger.warn("Imagen no válida: {}", ex.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage",
                    messageSource.getMessage("msg.establecimiento.image.invalid", null, locale));
            return "redirect:/establecimientos/new";

        } catch (Exception e) {
            logger.error("Error al insertar el establecimiento {}: {}", establecimientoDTO.getNombre(), e.getMessage(), e);
            String errorMessage = messageSource.getMessage("msg.establecimiento-controller.insert.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            return "redirect:/establecimientos/new";
        }
    }

    /**
     * Actualiza un establecimiento que ya existe.
     *
     * @param establecimientoDTO datos del formulario
     * @param result             errores de validación del formulario
     * @param imagenFile         imagen nueva (opcional)
     * @param redirectAttributes para enviar mensajes al redirigir
     * @param locale             idioma actual
     * @param principal          usuario que ha iniciado sesión
     * @return redirección al listado o la vista del formulario si hay errores
     */
    @PostMapping("/update")
    public String updateEstablecimiento(@Valid @ModelAttribute("establecimiento") EstablecimientoUpdateDTO establecimientoDTO,
                                        BindingResult result,
                                        @RequestParam(value = "imagenFile", required = false) MultipartFile imagenFile,
                                        RedirectAttributes redirectAttributes,
                                        Locale locale,
                                        Principal principal) {

        logger.info("Actualizando establecimiento con ID {}", establecimientoDTO.getId());

        if (result.hasErrors()) {
            return "views/establecimiento/establecimiento-form";
        }

        try {
            establecimientoService.update(principal.getName(), establecimientoDTO, imagenFile);
            logger.info("Establecimiento con ID {} actualizado con éxito.", establecimientoDTO.getId());
            return "redirect:/establecimientos";

        } catch (InvalidDataException ex) {
            // El nombre no tiene ninguna letra: se marca el error en el propio campo del formulario
            logger.warn("Dato no válido: {}", ex.getMessage());
            result.rejectValue("nombre", "msg.establecimiento.nombre.letras");
            return "views/establecimiento/establecimiento-form";

        } catch (DuplicateResourceException ex) {
            logger.warn("Ya existe otro establecimiento {} en {}.", establecimientoDTO.getNombre(), establecimientoDTO.getDireccion());
            result.rejectValue("nombre", "msg.establecimiento-controller.duplicado");
            return "views/establecimiento/establecimiento-form";

        } catch (ResourceNotFoundException ex) {
            logger.warn("No se encontró el establecimiento con ID {}", establecimientoDTO.getId());
            String msg = messageSource.getMessage("msg.establecimiento-controller.notFound", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            return "redirect:/establecimientos";

        } catch (InvalidFileException ex) {
            logger.warn("Imagen no válida: {}", ex.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage",
                    messageSource.getMessage("msg.establecimiento.image.invalid", null, locale));
            return "redirect:/establecimientos/edit?id=" + establecimientoDTO.getId();

        } catch (AccessDeniedException ex) {
            // Es de otro usuario: se deja pasar para que Spring Security muestre el error 403
            logger.warn("Acceso denegado al establecimiento con ID {}", establecimientoDTO.getId());
            throw ex;

        } catch (Exception e) {
            logger.error("Error al actualizar el establecimiento con ID {}: {}", establecimientoDTO.getId(), e.getMessage(), e);
            String errorMessage = messageSource.getMessage("msg.establecimiento-controller.update.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            return "redirect:/establecimientos/edit?id=" + establecimientoDTO.getId();
        }
    }

    /**
     * Borra un establecimiento. Si todavía tiene tipos de entrada no se borra y se muestra un aviso.
     *
     * @param id                 id del establecimiento que se quiere borrar
     * @param redirectAttributes para enviar mensajes al redirigir
     * @param locale             idioma actual
     * @param principal          usuario que ha iniciado sesión
     * @return redirección al listado
     */
    @PostMapping("/delete")
    public String deleteEstablecimiento(@RequestParam("id") Long id,
                                        RedirectAttributes redirectAttributes,
                                        Locale locale,
                                        Principal principal) {

        logger.info("Eliminando establecimiento con ID {}", id);

        try {
            establecimientoService.delete(principal.getName(), id);
            logger.info("Establecimiento con ID {} eliminado con éxito.", id);

        } catch (ResourceNotFoundException ex) {
            logger.warn("No se encontró el establecimiento con ID {}", id);
            String msg = messageSource.getMessage("msg.establecimiento-controller.notFound", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", msg);

        } catch (ResourceInUseException ex) {
            logger.warn("El establecimiento con ID {} tiene tipos de entrada y no se puede borrar.", id);
            String msg = messageSource.getMessage("msg.establecimiento-controller.delete.inUse", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", msg);

        } catch (AccessDeniedException ex) {
            // Es de otro usuario: se deja pasar para que Spring Security muestre el error 403
            logger.warn("Acceso denegado al establecimiento con ID {}", id);
            throw ex;

        } catch (Exception e) {
            logger.error("Error al eliminar el establecimiento con ID {}: {}", id, e.getMessage(), e);
            String msg = messageSource.getMessage("msg.establecimiento-controller.delete.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", msg);
        }
        return "redirect:/establecimientos";
    }

    /**
     * Muestra el detalle de un establecimiento con la lista de sus tipos de entrada.
     *
     * @param id                 id del establecimiento
     * @param model              modelo para pasar datos a la vista
     * @param redirectAttributes para enviar mensajes al redirigir
     * @param locale             idioma actual
     * @param principal          usuario que ha iniciado sesión
     * @return la vista de detalle o una redirección al listado si hay error
     */
    @GetMapping("/detail")
    public String showDetail(@RequestParam("id") Long id,
                             Model model,
                             RedirectAttributes redirectAttributes,
                             Locale locale,
                             Principal principal) {

        logger.info("Mostrando detalle del establecimiento con ID {}", id);

        try {
            EstablecimientoDetailDTO establecimientoDTO = establecimientoService.getDetail(principal.getName(), id);
            model.addAttribute("establecimiento", establecimientoDTO);
            return "views/establecimiento/establecimiento-detail";

        } catch (ResourceNotFoundException ex) {
            String msg = messageSource.getMessage("msg.establecimiento-controller.notFound", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            return "redirect:/establecimientos";

        } catch (AccessDeniedException ex) {
            // Es de otro usuario: se deja pasar para que Spring Security muestre el error 403
            logger.warn("Acceso denegado al establecimiento con ID {}", id);
            throw ex;

        } catch (Exception e) {
            logger.error("Error al obtener el detalle del establecimiento {}: {}", id, e.getMessage(), e);
            String msg = messageSource.getMessage("msg.establecimiento-controller.detail.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            return "redirect:/establecimientos";
        }
    }
}
