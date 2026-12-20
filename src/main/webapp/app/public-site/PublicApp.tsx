import React from 'react';
import { Route, Routes } from 'react-router-dom';
import { Layout } from './components/Layout';
import { About } from './pages/About';
import { Contact } from './pages/Contact';
import { Home } from './pages/Home';
import { NotFound, PolicyPage, Search, Sitemap, ThankYou } from './pages/Misc';
import { ProductDetail, Products } from './pages/Products';
import { ServiceDetail, Services } from './pages/Services';

/** Routes of the public website. CMS routes (see routes-config.ts) are served by the JHipster app. */
export const PublicApp = () => (
  <Layout>
    <Routes>
      <Route path="/" element={<Home />} />
      <Route path="/about" element={<About />} />
      <Route path="/services" element={<Services />} />
      <Route path="/services/:slug" element={<ServiceDetail />} />
      <Route path="/products" element={<Products />} />
      <Route path="/products/:slug" element={<ProductDetail />} />
      <Route path="/contact" element={<Contact />} />
      <Route path="/search" element={<Search />} />
      <Route path="/sitemap" element={<Sitemap />} />
      <Route path="/thank-you" element={<ThankYou />} />
      <Route path="/:slug" element={<PolicyPage />} />
      <Route path="*" element={<NotFound />} />
    </Routes>
  </Layout>
);
