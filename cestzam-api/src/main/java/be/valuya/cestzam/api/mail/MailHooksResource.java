package be.valuya.cestzam.api.mail;

import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;

import javax.validation.constraints.Size;
import javax.ws.rs.Consumes;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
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
