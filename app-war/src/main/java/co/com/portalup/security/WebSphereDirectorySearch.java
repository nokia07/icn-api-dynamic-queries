package co.com.portalup.security;

import co.com.portalup.dto.DirectoryEntryResponse;
import co.com.portalup.entity.PrincipalType;
import com.ibm.websphere.security.UserRegistry;
import java.util.ArrayList;
import java.util.List;
import javax.naming.InitialContext;
import javax.rmi.PortableRemoteObject;
import org.springframework.stereotype.Component;

/**
 * Busca en el registro de usuarios de WebSphere (JNDI "UserRegistry", el mismo que autentica la LTPA de ICN), así que
 * lo que devuelve es lo que después ve WebSphereUserGroupsProvider: name es el DN normalizado del uniqueId (o el nombre
 * de inicio de sesión / el uniqueId si no es un DN), igual a uno de los nombres de UserIdentity para ese usuario o grupo.
 */
@Component
public class WebSphereDirectorySearch implements DirectorySearch {

    @Override
    public List<DirectoryEntryResponse> search(PrincipalType type, String text, int limit) throws Exception {
        UserRegistry registry = (UserRegistry) PortableRemoteObject.narrow(
                new InitialContext().lookup("UserRegistry"), UserRegistry.class);
        boolean user = type == PrincipalType.USER;
        String pattern = "*" + text.replace("*", "") + "*";
        List<?> names = (user ? registry.getUsers(pattern, limit) : registry.getGroups(pattern, limit)).getList();
        List<DirectoryEntryResponse> entries = new ArrayList<>();
        for (Object item : names) {
            String securityName = String.valueOf(item);
            String uniqueId = user ? registry.getUniqueUserId(securityName) : registry.getUniqueGroupId(securityName);
            UserIdentity.Entry entry = UserIdentity.Entry.parse(user ? securityName : null, uniqueId);
            String displayName = user ? registry.getUserDisplayName(securityName) : registry.getGroupDisplayName(securityName);
            entries.add(new DirectoryEntryResponse(type, storedName(entry),
                    displayName == null || displayName.trim().isEmpty() ? entry.getShortName() : displayName.trim()));
        }
        return entries;
    }

    /** El nombre con que se guarda y se compara: el DN si lo hay, si no el nombre (inicio de sesión o uniqueId). */
    static String storedName(UserIdentity.Entry entry) {
        return UserIdentity.normalize(entry.getDn() != null ? entry.getDn() : entry.getName());
    }
}
