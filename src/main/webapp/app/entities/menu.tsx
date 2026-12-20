import React from 'react';

import MenuItem from 'app/shared/layout/menus/menu-item';

const EntitiesMenu = () => {
  return (
    <>
      {/* prettier-ignore */}
      <MenuItem icon="asterisk" to="/site-setting">
        Site Setting
      </MenuItem>
      <MenuItem icon="asterisk" to="/service-offering">
        Service Offering
      </MenuItem>
      <MenuItem icon="asterisk" to="/product">
        Product
      </MenuItem>
      <MenuItem icon="asterisk" to="/product-image">
        Product Image
      </MenuItem>
      <MenuItem icon="asterisk" to="/highlight">
        Highlight
      </MenuItem>
      <MenuItem icon="asterisk" to="/site-page">
        Site Page
      </MenuItem>
      <MenuItem icon="asterisk" to="/media-asset">
        Media Asset
      </MenuItem>
      <MenuItem icon="asterisk" to="/enquiry">
        Enquiry
      </MenuItem>
      {/* jhipster-needle-add-entity-to-menu - JHipster will add entities to the menu here */}
    </>
  );
};

export default EntitiesMenu;
