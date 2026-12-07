package ApplicationBusinessRules.DataAccessInterface;

import Entities.Position;

import java.util.List;

/* Interface Overview:
Read-only access to the user's current positions in a symbol.
Returns an empty list when there are none; never null.
 */

public interface PositionGateway {
    List<Position> getPositions(String symbol);
}
