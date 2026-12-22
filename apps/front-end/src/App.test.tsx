import { expect, test } from '@jest/globals';
import { render, screen } from '@testing-library/react';
import App from './App';

test('shows the welcome heading', () => {
  render(<App />);

  expect(screen.getByRole('heading', { name: /hello world/i })).toBeInTheDocument();
});
