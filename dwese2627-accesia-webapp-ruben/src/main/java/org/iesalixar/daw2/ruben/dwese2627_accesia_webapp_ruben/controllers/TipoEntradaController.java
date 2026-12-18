package org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.controllers;

import jakarta.validation.Valid;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.EstablecimientoDTO;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.TipoEntradaCreateDTO;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.TipoEntradaDTO;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.TipoEntradaDetailDTO;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.dtos.TipoEntradaUpdateDTO;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.exceptions.DuplicateResourceException;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.exceptions.InvalidDataException;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.exceptions.ResourceNotFoundException;
import org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.services.TipoEntradaService;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;
import java.util.Locale;

/**
 * Controlador que gestiona el CRUD de tipos de entrada (listado, detalle, alta, edición y borrado).
 * Usa TipoEntradaService para la lógica y para rellenar el desplegable de establecimientos.
 */
@Controller
@RequestMapping("/tipos-entrada")
public class TipoEntradaController {

    private static final Logger logger = LoggerFactory.getLogger(TipoEntradaController.class);

    /**
     * Sirve para leer los mensajes de los ficheros messages_es y messages_en según el idioma.
     */
    @Autowired
    private MessageSource messageSource;

    /**
     * Servicio con la lógica del CRUD de tipos de entrada.
     */
    @Autowired
    private TipoEntradaService tipoEntradaService;

    /**
     * Muestra el listado de tipos de entrada paginado y ordenado, con el nombre de su establecimiento.
     *
     * @param pageable página, tamaño y ordenación (por defecto 10 por página ordenados por nombre)
     * @param model    modelo para pasar datos a la vista
     * @param locale   idioma actual
     * @param principal usuario que ha iniciado sesión
     * @return la vista del listado de tipos de entrada
     */
    @GetMapping
    public String listTiposEntrada(
            @PageableDefault(size = 10, sort = "nombre", direction = Sort.Direction.ASC) Pageable pageable,
            Model model,
            Locale locale,
            Principal principal) {

        logger.info("Listando tipos de entrada page={}, size={}, sort={}",
                pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort());

        try {
            Page<TipoEntradaDTO> paginaTipos = tipoEntradaService.list(principal.getName(), pageable);

            logger.info("Se han cargado {} tipos de entrada en la página {}.",
                    paginaTipos.getNumberOfElements(), paginaTipos.getNumber());

            model.addAttribute("page", paginaTipos);

            // Para mantener la ordenación actual en los enlaces de la vista (sort=campo,asc|desc)
            String sortParam = "nombre,asc";
            if (paginaTipos.getSort().isSorted()) {
                Sort.Order orden = paginaTipos.getSort().iterator().next();
                sortParam = orden.getProperty() + "," + orden.getDirection().name().toLowerCase();
            }
            model.addAttribute("sortParam", sortParam);
        } catch (Exception e) {
            logger.error("Error al listar los tipos de entrada: {}", e.getMessage(), e);
            String errorMessage = messageSource.getMessage("msg.tipoEntrada-controller.list.error", null, locale);
            model.addAttribute("errorMessage", errorMessage);
        }
        return "views/tipo-entrada/tipo-entrada-list";
    }

    /**
     * Muestra el formulario vacío para crear un tipo de entrada, con el desplegable de establecimientos.
     *
     * @param model  modelo para pasar datos a la vista
     * @param locale idioma actual
     * @param principal usuario que ha iniciado sesión
     * @return la vista del formulario
     */
    @GetMapping("/new")
    public String showNewForm(Model model, Locale locale,
                              Principal principal) {
        logger.info("Mostrando formulario para nuevo tipo de entrada.");
        try {
            model.addAttribute("tipoEntrada", new TipoEntradaCreateDTO());
            model.addAttribute("listaEstablecimientos", tipoEntradaService.listEstablecimientosForSelect(principal.getName()));
        } catch (Exception e) {
            logger.error("Error al cargar los establecimientos para el formulario: {}", e.getMessage(), e);
            String errorMessage = messageSource.getMessage("msg.tipoEntrada-controller.edit.error", null, locale);
            model.addAttribute("errorMessage", errorMessage);
        }
        return "views/tipo-entrada/tipo-entrada-form";
    }

    /**
     * Muestra el formulario de edición con los datos del tipo de entrada y su establecimiento ya seleccionado.
     *
     * @param id                 id del tipo de entrada que se quiere editar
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

        logger.info("Mostrando formulario de edición para el tipo de entrada con ID {}", id);

        try {
            TipoEntradaUpdateDTO tipoDTO = tipoEntradaService.getForEdit(principal.getName(), id);
            model.addAttribute("tipoEntrada", tipoDTO);
            model.addAttribute("listaEstablecimientos", tipoEntradaService.listEstablecimientosForSelect(principal.getName()));
            return "views/tipo-entrada/tipo-entrada-form";

        } catch (ResourceNotFoundException ex) {
            logger.warn("No se encontró el tipo de entrada con ID {}", id);
            String msg = messageSource.getMessage("msg.tipoEntrada-controller.notFound", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            return "redirect:/tipos-entrada";

        } catch (AccessDeniedException ex) {
            // Es de otro usuario: se deja pasar para que Spring Security muestre el error 403
            logger.warn("Acceso denegado al tipo de entrada con ID {}", id);
            throw ex;

        } catch (Exception e) {
            logger.error("Error al obtener el tipo de entrada con ID {}: {}", id, e.getMessage(), e);
            String msg = messageSource.getMessage("msg.tipoEntrada-controller.edit.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            return "redirect:/tipos-entrada";
        }
    }

    /**
     * Guarda un tipo de entrada nuevo.
     * Primero se comprueban las validaciones del DTO, después el servicio comprueba
     * que el cupo no supere el aforo y que el nombre no esté repetido en ese establecimiento.
     *
     * @param tipoDTO            datos del formulario
     * @param result             errores de validación del formulario
     * @param redirectAttributes para enviar mensajes al redirigir
     * @param model              modelo para pasar datos a la vista
     * @param locale             idioma actual
     * @param principal          usuario que ha iniciado sesión
     * @return redirección al listado o la vista del formulario si hay errores
     */
    @PostMapping("/insert")
    public String insertTipoEntrada(@Valid @ModelAttribute("tipoEntrada") TipoEntradaCreateDTO tipoDTO,
                                    BindingResult result,
                                    RedirectAttributes redirectAttributes,
                                    Model model,
                                    Locale locale,
                                    Principal principal) {

        logger.info("Insertando nuevo tipo de entrada {}", tipoDTO.getNombre());

        // Se cargan los establecimientos (hacen falta para el select)
        List<EstablecimientoDTO> establecimientos = tipoEntradaService.listEstablecimientosForSelect(principal.getName());

        // Si hay errores, se vuelve al formulario (con el select de establecimientos cargado)
        if (result.hasErrors()) {
            model.addAttribute("listaEstablecimientos", establecimientos);
            return "views/tipo-entrada/tipo-entrada-form";
        }

        try {
            tipoEntradaService.create(principal.getName(), tipoDTO);
            logger.info("Tipo de entrada {} insertado con éxito.", tipoDTO.getNombre());
            return "redirect:/tipos-entrada";

        } catch (InvalidDataException ex) {
            // El cupo es mayor que el aforo: se marca el error en el propio campo del formulario
            logger.warn("Dato no válido: {}", ex.getMessage());
            result.rejectValue("cupo", "msg.tipoEntrada.cupo.mayorQueAforo");
            model.addAttribute("listaEstablecimientos", establecimientos);
            return "views/tipo-entrada/tipo-entrada-form";

        } catch (DuplicateResourceException ex) {
            // El establecimiento ya tiene un tipo de entrada con ese nombre: error en el propio campo
            logger.warn("El establecimiento {} ya tiene un tipo de entrada {}.", tipoDTO.getEstablecimientoId(), tipoDTO.getNombre());
            result.rejectValue("nombre", "msg.tipoEntrada-controller.nombreExiste");
            model.addAttribute("listaEstablecimientos", establecimientos);
            return "views/tipo-entrada/tipo-entrada-form";

        } catch (ResourceNotFoundException ex) {
            // El establecimiento elegido no existe (por ejemplo, porque se ha borrado mientras tanto)
            logger.warn("El establecimiento con ID {} no existe.", tipoDTO.getEstablecimientoId());
            result.rejectValue("establecimientoId", "msg.tipoEntrada-controller.establecimientoNotFound");
            model.addAttribute("listaEstablecimientos", establecimientos);
            return "views/tipo-entrada/tipo-entrada-form";

        } catch (AccessDeniedException ex) {
            // Es de otro usuario: se deja pasar para que Spring Security muestre el error 403
            logger.warn("Acceso denegado al establecimiento con ID {}", tipoDTO.getEstablecimientoId());
            throw ex;

        } catch (Exception e) {
            logger.error("Error al insertar el tipo de entrada {}: {}", tipoDTO.getNombre(), e.getMessage(), e);
            String errorMessage = messageSource.getMessage("msg.tipoEntrada-controller.insert.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            return "redirect:/tipos-entrada/new";
        }
    }

    /**
     * Actualiza un tipo de entrada que ya existe.
     *
     * @param tipoDTO            datos del formulario
     * @param result             errores de validación del formulario
     * @param redirectAttributes para enviar mensajes al redirigir
     * @param model              modelo para pasar datos a la vista
     * @param locale             idioma actual
     * @param principal          usuario que ha iniciado sesión
     * @return redirección al listado o la vista del formulario si hay errores
     */
    @PostMapping("/update")
    public String updateTipoEntrada(@Valid @ModelAttribute("tipoEntrada") TipoEntradaUpdateDTO tipoDTO,
                                    BindingResult result,
                                    RedirectAttributes redirectAttributes,
                                    Model model,
                                    Locale locale,
                                    Principal principal) {

        logger.info("Actualizando tipo de entrada con ID {}", tipoDTO.getId());

        List<EstablecimientoDTO> establecimientos = tipoEntradaService.listEstablecimientosForSelect(principal.getName());

        if (result.hasErrors()) {
            model.addAttribute("listaEstablecimientos", establecimientos);
            return "views/tipo-entrada/tipo-entrada-form";
        }

        try {
            tipoEntradaService.update(principal.getName(), tipoDTO);
            logger.info("Tipo de entrada con ID {} actualizado con éxito.", tipoDTO.getId());
            return "redirect:/tipos-entrada";

        } catch (InvalidDataException ex) {
            // El cupo es mayor que el aforo: se marca el error en el propio campo del formulario
            logger.warn("Dato no válido: {}", ex.getMessage());
            result.rejectValue("cupo", "msg.tipoEntrada.cupo.mayorQueAforo");
            model.addAttribute("listaEstablecimientos", establecimientos);
            return "views/tipo-entrada/tipo-entrada-form";

        } catch (DuplicateResourceException ex) {
            logger.warn("El establecimiento {} ya tiene otro tipo de entrada {}.", tipoDTO.getEstablecimientoId(), tipoDTO.getNombre());
            result.rejectValue("nombre", "msg.tipoEntrada-controller.nombreExiste");
            model.addAttribute("listaEstablecimientos", establecimientos);
            return "views/tipo-entrada/tipo-entrada-form";

        } catch (ResourceNotFoundException ex) {
            // Puede faltar el tipo de entrada o el establecimiento: se comprueba cuál ha sido
            if ("establecimiento".equals(ex.getResource())) {
                logger.warn("El establecimiento con ID {} no existe.", tipoDTO.getEstablecimientoId());
                result.rejectValue("establecimientoId", "msg.tipoEntrada-controller.establecimientoNotFound");
                model.addAttribute("listaEstablecimientos", establecimientos);
                return "views/tipo-entrada/tipo-entrada-form";
            }
            logger.warn("No se encontró el tipo de entrada con ID {}", tipoDTO.getId());
            String msg = messageSource.getMessage("msg.tipoEntrada-controller.notFound", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            return "redirect:/tipos-entrada";

        } catch (AccessDeniedException ex) {
            // Es de otro usuario: se deja pasar para que Spring Security muestre el error 403
            logger.warn("Acceso denegado al tipo de entrada con ID {}", tipoDTO.getId());
            throw ex;

        } catch (Exception e) {
            logger.error("Error al actualizar el tipo de entrada con ID {}: {}", tipoDTO.getId(), e.getMessage(), e);
            String errorMessage = messageSource.getMessage("msg.tipoEntrada-controller.update.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            return "redirect:/tipos-entrada/edit?id=" + tipoDTO.getId();
        }
    }

    /**
     * Borra un tipo de entrada.
     *
     * @param id                 id del tipo de entrada que se quiere borrar
     * @param redirectAttributes para enviar mensajes al redirigir
     * @param locale             idioma actual
     * @param principal          usuario que ha iniciado sesión
     * @return redirección al listado
     */
    @PostMapping("/delete")
    public String deleteTipoEntrada(@RequestParam("id") Long id,
                                    RedirectAttributes redirectAttributes,
                                    Locale locale,
                                    Principal principal) {

        logger.info("Eliminando tipo de entrada con ID {}", id);

        try {
            tipoEntradaService.delete(principal.getName(), id);
            logger.info("Tipo de entrada con ID {} eliminado con éxito.", id);

        } catch (ResourceNotFoundException ex) {
            logger.warn("No se encontró el tipo de entrada con ID {}", id);
            String msg = messageSource.getMessage("msg.tipoEntrada-controller.notFound", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", msg);

        } catch (AccessDeniedException ex) {
            // Es de otro usuario: se deja pasar para que Spring Security muestre el error 403
            logger.warn("Acceso denegado al tipo de entrada con ID {}", id);
            throw ex;

        } catch (Exception e) {
            logger.error("Error al eliminar el tipo de entrada con ID {}: {}", id, e.getMessage(), e);
            String msg = messageSource.getMessage("msg.tipoEntrada-controller.delete.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", msg);
        }
        return "redirect:/tipos-entrada";
    }

    /**
     * Muestra el detalle de un tipo de entrada con los datos de su establecimiento.
     *
     * @param id                 id del tipo de entrada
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

        logger.info("Mostrando detalle del tipo de entrada con ID {}", id);

        try {
            TipoEntradaDetailDTO tipoDTO = tipoEntradaService.getDetail(principal.getName(), id);
            model.addAttribute("tipoEntrada", tipoDTO);
            return "views/tipo-entrada/tipo-entrada-detail";

        } catch (ResourceNotFoundException ex) {
            String msg = messageSource.getMessage("msg.tipoEntrada-controller.notFound", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            return "redirect:/tipos-entrada";

        } catch (AccessDeniedException ex) {
            // Es de otro usuario: se deja pasar para que Spring Security muestre el error 403
            logger.warn("Acceso denegado al tipo de entrada con ID {}", id);
            throw ex;

        } catch (Exception e) {
            logger.error("Error al obtener el detalle del tipo de entrada {}: {}", id, e.getMessage(), e);
            String msg = messageSource.getMessage("msg.tipoEntrada-controller.detail.error", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            return "redirect:/tipos-entrada";
        }
    }
}
