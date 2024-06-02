package be.valuya.cestzam.api.mail;

import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;

import jakarta.validation.constraints.Size;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.io.InputStream;

@Path("mail/hooks")
@Produces(MediaType.APPLICATION_JSON)
public interface MailHooksResource {

    @POST
    @Path("/mime")
    @Consumes(MediaType.WILDCARD)
    void onNewMimeMessage(
            @HeaderParam("x-mail-from") String mailFrom,
            @HeaderParam("x-rcpt-to") String rcptTo,
            @RequestBody @Size(max = 65536) InputStream content);

    @POST
    @Path("/mailgun")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    void onNewMailgunMimeMessage(
            @RequestBody MultipartFormDataInput content
    );

}
